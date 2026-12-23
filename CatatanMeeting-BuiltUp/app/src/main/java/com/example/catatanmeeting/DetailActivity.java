package com.example.catatanmeeting;

import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.catatanmeeting.data.ActionItem;
import com.example.catatanmeeting.data.Meeting;
import com.example.catatanmeeting.ui.MeetingViewModel;
import com.example.catatanmeeting.util.NotificationHelper;
import com.example.catatanmeeting.util.PdfExporter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private MeetingViewModel viewModel;
    private Meeting meeting;
    private long meetingId;
    private LinearLayout llActionItems;
    private boolean deleting;
    private SummaryViewModel summary;
    private TextView summaryText;
    private View generate, copy;
    private ApiKeyStore keys;

    private String discussion() {
        return meeting == null || meeting.getDiscussionPoints() == null
                ? "" : meeting.getDiscussionPoints().trim();
    }

    private void showSummary(SummaryViewModel.Result result) {
        boolean busy = result != null && result.loading;
        boolean current = result != null && discussion().equals(result.source);
        generate.setEnabled(!busy && meeting != null);
        summaryText.setVisibility(current ? View.VISIBLE : View.GONE);
        summaryText.setText(current ? result.text : "");
        copy.setVisibility(current && result.success ? View.VISIBLE : View.GONE);
    }

    private void confirmSummary() {
        String source = discussion();
        if (source.isEmpty()) {
            Toast.makeText(this, "Isi Poin Pembahasan melalui menu Edit terlebih dahulu.", Toast.LENGTH_LONG).show();
            return;
        }
        if (!BuildConfig.DEMO_KEY.isEmpty()) {
            summary.summarize(BuildConfig.DEMO_KEY, source);
            return;
        }
        if (keys.exists()) {
            try {
                summary.summarize(keys.read(), source);
                return;
            } catch (Exception failure) {
                Toast.makeText(this, "Kunci tidak bisa dibaca. Masukkan kembali atau hapus melalui menu Kunci AI.", Toast.LENGTH_LONG).show();
            }
        }
        configureKey(source);
    }

    private void configureKey(String source) {
        boolean saved = keys.exists();
        EditText input = new EditText(this);
        input.setHint("API key OpenRouter");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        input.setSingleLine(true);
        if (android.os.Build.VERSION.SDK_INT >= 26)
            input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setPadding(padding, 0, padding, 0);
        container.addView(input, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(saved ? "Ganti kunci AI" : "Siapkan AI")
                .setMessage("Isi Poin Pembahasan akan dikirim ke OpenRouter dan penyedia model gratis. "
                        + "Hindari data rahasia. Periksa kembali hasil AI.\n\n"
                        + "Masukkan kunci dari openrouter.ai/keys satu kali. Kunci disimpan terenkripsi di perangkat ini. Kelola melalui menu Kunci AI.")
                .setView(container)
                .setNegativeButton("Batal", null)
                .setNeutralButton(saved ? "Hapus" : null, null)
                .setPositiveButton(source == null ? "Simpan" : "Simpan & kirim", null).show();
        if (saved) dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            try {
                keys.clear();
                dialog.dismiss();
                Toast.makeText(this, "Kunci AI dihapus", Toast.LENGTH_SHORT).show();
            } catch (Exception failure) {
                input.setError("Gagal menghapus kunci.");
            }
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String key = input.getText().toString().trim();
            if (!key.matches("sk-or-[!-~]+")) {
                input.setError("Masukkan kunci OpenRouter berawalan sk-or- tanpa spasi.");
                return;
            }
            try {
                keys.save(key);
            } catch (Exception failure) {
                input.setError("Kunci tidak dapat disimpan. Coba hapus kunci lama melalui menu Kunci AI.");
                return;
            }
            dialog.dismiss();
            if (source == null) Toast.makeText(this, "Kunci AI tersimpan", Toast.LENGTH_SHORT).show();
            else if (!deleting && source.equals(discussion())) summary.summarize(key, source);
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        meetingId = getIntent().getLongExtra("meeting_id", -1);
        if (meetingId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(MeetingViewModel.class);
        llActionItems = findViewById(R.id.llActionItems);
        keys = new ApiKeyStore(this);
        summary = new ViewModelProvider(this).get(SummaryViewModel.class);
        summaryText = findViewById(R.id.tvSummary);
        generate = findViewById(R.id.btnSummary);
        copy = findViewById(R.id.btnCopySummary);
        generate.setOnClickListener(v -> confirmSummary());
        copy.setOnClickListener(v -> {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText("Ringkasan AI", summaryText.getText()));
            if (android.os.Build.VERSION.SDK_INT < 33)
                Toast.makeText(this, "Ringkasan disalin", Toast.LENGTH_SHORT).show();
        });
        summary.result().observe(this, this::showSummary);

        viewModel.getMeetingByIdLive(meetingId).observe(this, m -> {
            if (m == null) {
                if (deleting) return;
                Toast.makeText(this, "Meeting tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            meeting = m;
            bindData();
            showSummary(summary.result().getValue());
        });
    }

    private void bindData() {
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvDateTime = findViewById(R.id.tvDateTime);
        Chip chipStatus = findViewById(R.id.chipStatus);
        TextView tvParticipants = findViewById(R.id.tvParticipants);
        TextView tvDiscussion = findViewById(R.id.tvDiscussion);

        tvTitle.setText(meeting.getTitle());

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy • HH:mm", new Locale("id", "ID"));
        tvDateTime.setText(sdf.format(new Date(meeting.getDateTime())));

        chipStatus.setText(meeting.getStatus());
        tvParticipants.setText(
                meeting.getParticipants() == null || meeting.getParticipants().isEmpty()
                        ? "-"
                        : meeting.getParticipants()
        );
        tvDiscussion.setText(
                meeting.getDiscussionPoints() == null || meeting.getDiscussionPoints().isEmpty()
                        ? "-"
                        : meeting.getDiscussionPoints()
        );

        llActionItems.removeAllViews();
        List<ActionItem> items = meeting.getActionItems();
        if (items != null) {
            for (ActionItem item : items) {
                CheckBox cb = new CheckBox(this);
                cb.setText(item.getText());
                cb.setChecked(item.isDone());
                if (item.isDone()) {
                    cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                }
                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    item.setDone(isChecked);
                    viewModel.update(meeting);
                    if (isChecked) {
                        cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    } else {
                        cb.setPaintFlags(cb.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                    }
                });
                llActionItems.addView(cb);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        if (!BuildConfig.DEMO_KEY.isEmpty()) menu.removeItem(R.id.action_ai_key);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ai_key) {
            configureKey(null);
            return true;
        }
        if (id == R.id.action_edit) {
            Intent intent = new Intent(this, FormActivity.class);
            intent.putExtra("meeting_id", meetingId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Meeting")
                    .setMessage("Yakin ingin menghapus meeting ini? Tindakan tidak bisa dibatalkan.")
                    .setPositiveButton("Hapus", (d, w) -> {
                        deleting = true;
                        Meeting deleted = meeting;
                        NotificationHelper.cancelReminder(this, meetingId);
                        viewModel.delete(meeting);
                        Snackbar.make(findViewById(android.R.id.content),
                                        "Meeting dihapus", Snackbar.LENGTH_LONG)
                                .setAction("Batal", v -> {
                                    deleting = false;
                                    viewModel.insert(deleted);
                                    NotificationHelper.scheduleReminder(this, deleted);
                                    Toast.makeText(this, "Penghapusan dibatalkan", Toast.LENGTH_SHORT).show();
                                })
                                .addCallback(new Snackbar.Callback() {
                                    @Override public void onDismissed(Snackbar transientBottomBar, int event) {
                                        if (deleting) finish();
                                    }
                                })
                                .show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        } else if (id == R.id.action_share) {
            shareMeeting();
            return true;
        } else if (id == R.id.action_export_pdf) {
            exportPdf();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareMeeting() {
        if (meeting == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
        StringBuilder sb = new StringBuilder();
        sb.append("📌 ").append(meeting.getTitle()).append("\n");
        sb.append("🗓 ").append(sdf.format(new Date(meeting.getDateTime()))).append("\n");
        sb.append("📊 Status: ").append(meeting.getStatus()).append("\n");
        if (meeting.getParticipants() != null && !meeting.getParticipants().isEmpty()) {
            sb.append("👥 Peserta: ").append(meeting.getParticipants()).append("\n");
        }
        if (meeting.getDiscussionPoints() != null && !meeting.getDiscussionPoints().isEmpty()) {
            sb.append("\nPoin pembahasan:\n").append(meeting.getDiscussionPoints()).append("\n");
        }
        List<ActionItem> items = meeting.getActionItems();
        if (items != null && !items.isEmpty()) {
            sb.append("\nAction Items:\n");
            for (ActionItem ai : items) {
                sb.append(ai.isDone() ? "✅ " : "⬜ ").append(ai.getText()).append("\n");
            }
        }

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, "Catatan Meeting: " + meeting.getTitle());
        share.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(share, "Bagikan catatan"));
    }

    private void exportPdf() {
        if (meeting == null) return;
        Toast.makeText(this, "Membuat PDF...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                Uri uri = PdfExporter.exportToPdf(this, meeting);
                runOnUiThread(() -> {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("application/pdf");
                    share.putExtra(Intent.EXTRA_STREAM, uri);
                    share.putExtra(Intent.EXTRA_SUBJECT, "Catatan Meeting: " + meeting.getTitle());
                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(share, "Bagikan / Simpan PDF"));
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Gagal membuat PDF: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}
