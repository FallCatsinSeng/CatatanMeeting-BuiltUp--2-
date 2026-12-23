package com.example.catatanmeeting;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.catatanmeeting.data.ActionItem;
import com.example.catatanmeeting.data.Meeting;
import com.example.catatanmeeting.ui.MeetingViewModel;
import com.example.catatanmeeting.util.NotificationHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FormActivity extends AppCompatActivity {

    private MeetingViewModel viewModel;
    private Meeting meeting;
    private boolean isEdit = false;
    private long meetingId = -1;

    private TextInputEditText etTitle, etParticipants, etDiscussion, etNewAction;
    private MaterialButton btnDate, btnTime, btnSave, btnAddAction;
    private Spinner spinnerStatus, spinnerReminder;
    private LinearLayout llActionItems;

    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", new Locale("id", "ID"));
    private List<ActionItem> actionItems = new ArrayList<>();

    private static final int[] REMINDER_VALUES = {0, 5, 15, 30, 60, 120};
    private static final String[] REMINDER_LABELS = {
            "Tidak ada", "5 menit sebelumnya", "15 menit sebelumnya",
            "30 menit sebelumnya", "1 jam sebelumnya", "2 jam sebelumnya"
    };

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(MeetingViewModel.class);
        NotificationHelper.createChannel(this);
        requestNotificationPermissionIfNeeded();

        etTitle = findViewById(R.id.etTitle);
        etParticipants = findViewById(R.id.etParticipants);
        etDiscussion = findViewById(R.id.etDiscussion);
        etNewAction = findViewById(R.id.etNewAction);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSave = findViewById(R.id.btnSave);
        btnAddAction = findViewById(R.id.btnAddAction);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerReminder = findViewById(R.id.spinnerReminder);
        llActionItems = findViewById(R.id.llActionItems);

        spinnerStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Akan Datang", "Selesai", "Ditunda"}));

        spinnerReminder.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, REMINDER_LABELS));
        spinnerReminder.setSelection(2);

        meetingId = getIntent().getLongExtra("meeting_id", -1);
        isEdit = meetingId != -1;

        if (isEdit) {
            toolbar.setTitle("Edit Meeting");
            btnSave.setText("Simpan Perubahan");
            loadExisting();
        } else {
            updateDateTimeButtons();
        }

        btnDate.setOnClickListener(v -> showDatePicker());
        btnTime.setOnClickListener(v -> showTimePicker());
        btnAddAction.setOnClickListener(v -> addActionItem());
        btnSave.setOnClickListener(v -> saveMeeting());
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void loadExisting() {
        new Thread(() -> {
            meeting = viewModel.getMeetingById(meetingId);
            runOnUiThread(() -> {
                if (meeting == null) {
                    Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                etTitle.setText(meeting.getTitle());
                etParticipants.setText(meeting.getParticipants());
                etDiscussion.setText(meeting.getDiscussionPoints());
                calendar.setTimeInMillis(meeting.getDateTime());
                updateDateTimeButtons();

                String status = meeting.getStatus();
                if ("Selesai".equals(status)) spinnerStatus.setSelection(1);
                else if ("Ditunda".equals(status)) spinnerStatus.setSelection(2);
                else spinnerStatus.setSelection(0);

                int rem = meeting.getReminderMinutes();
                int remIndex = 2;
                for (int i = 0; i < REMINDER_VALUES.length; i++) {
                    if (REMINDER_VALUES[i] == rem) {
                        remIndex = i;
                        break;
                    }
                }
                spinnerReminder.setSelection(remIndex);

                actionItems = new ArrayList<>(meeting.getActionItems());
                refreshActionItemsUI();
            });
        }).start();
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            updateDateTimeButtons();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hour, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            updateDateTimeButtons();
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void updateDateTimeButtons() {
        btnDate.setText(dateFmt.format(calendar.getTime()));
        btnTime.setText(timeFmt.format(calendar.getTime()));
    }

    private void addActionItem() {
        String text = etNewAction.getText() != null ? etNewAction.getText().toString().trim() : "";
        if (text.isEmpty()) return;
        actionItems.add(new ActionItem(text));
        etNewAction.setText("");
        refreshActionItemsUI();
    }

    private void refreshActionItemsUI() {
        llActionItems.removeAllViews();
        for (int i = 0; i < actionItems.size(); i++) {
            final int index = i;
            ActionItem item = actionItems.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            row.setPadding(0, 4, 0, 4);

            CheckBox cb = new CheckBox(this);
            cb.setText(item.getText());
            cb.setChecked(item.isDone());
            if (item.isDone()) {
                cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }
            cb.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.setDone(isChecked);
                if (isChecked) {
                    cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    cb.setPaintFlags(cb.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                }
            });

            MaterialButton btnDelete = new MaterialButton(this, null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            btnDelete.setText("Hapus");
            btnDelete.setOnClickListener(v -> {
                actionItems.remove(index);
                refreshActionItemsUI();
            });

            row.addView(cb);
            row.addView(btnDelete);
            llActionItems.addView(row);
        }
    }

    private void saveMeeting() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        if (title.isEmpty()) {
            etTitle.setError("Judul wajib diisi");
            etTitle.requestFocus();
            return;
        }

        if (meeting == null) meeting = new Meeting();

        meeting.setTitle(title);
        meeting.setDateTime(calendar.getTimeInMillis());
        meeting.setParticipants(etParticipants.getText() != null ?
                etParticipants.getText().toString().trim() : "");
        meeting.setDiscussionPoints(etDiscussion.getText() != null ?
                etDiscussion.getText().toString().trim() : "");
        meeting.setStatus(spinnerStatus.getSelectedItem().toString());
        meeting.setActionItems(new ArrayList<>(actionItems));

        int remIndex = spinnerReminder.getSelectedItemPosition();
        if (remIndex < 0 || remIndex >= REMINDER_VALUES.length) remIndex = 0;
        meeting.setReminderMinutes(REMINDER_VALUES[remIndex]);

        btnSave.setEnabled(false);

        if (isEdit) {
            viewModel.update(meeting);
            NotificationHelper.scheduleReminder(this, meeting);
            offerExactAlarmSettingsIfNeeded();
            Toast.makeText(this, "Perubahan disimpan", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            new Thread(() -> {
                long id = viewModel.insertAndGetId(meeting);
                if (id > 0) {
                    meeting.setId(id);
                    NotificationHelper.scheduleReminder(FormActivity.this, meeting);
                }
                runOnUiThread(() -> {
                    offerExactAlarmSettingsIfNeeded();
                    Toast.makeText(this, "Meeting ditambahkan", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }).start();
        }
    }

    private void offerExactAlarmSettingsIfNeeded() {
        if (meeting.getReminderMinutes() > 0
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !NotificationHelper.canScheduleExactAlarms(this)) {
            Toast.makeText(this,
                    "Pengingat menggunakan jadwal perkiraan. Aktifkan alarm tepat untuk akurasi.",
                    Toast.LENGTH_LONG).show();
            NotificationHelper.openExactAlarmSettings(this);
        }
    }
}
