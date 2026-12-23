package com.example.catatanmeeting;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.catatanmeeting.data.Meeting;
import com.example.catatanmeeting.data.ActionItem;
import com.example.catatanmeeting.ui.MeetingAdapter;
import com.example.catatanmeeting.ui.MeetingViewModel;
import com.example.catatanmeeting.util.NotificationHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private MeetingViewModel viewModel;
    private MeetingAdapter adapter;
    private TextView tvEmpty;
    private RecyclerView rv;
    private TextView tvUpcomingCount, tvDoneCount, tvPendingActionCount;
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannel(this);
        requestNotificationPermissionIfNeeded();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        viewModel = new ViewModelProvider(this).get(MeetingViewModel.class);

        rv = findViewById(R.id.rvMeetings);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);
        tvDoneCount = findViewById(R.id.tvDoneCount);
        tvPendingActionCount = findViewById(R.id.tvPendingActionCount);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MeetingAdapter(meeting -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("meeting_id", meeting.getId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        viewModel.getMeetings().observe(this, meetings -> {
            adapter.setMeetings(meetings);
            updateDashboard(meetings);
            boolean empty = meetings == null || meetings.isEmpty();
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (empty) {
                tvEmpty.setText(etSearchHasValue()
                        ? "Tidak ada hasil\nCoba kata kunci atau filter lain."
                        : "Belum ada meeting\nTekan tombol + untuk membuat meeting baru.");
            }
        });

        TextInputEditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        Spinner sortSpinner = findViewById(R.id.spinnerSort);
        sortSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Terbaru", "Terdekat", "Judul A-Z"}));
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                adapter.setSortMode(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        ChipGroup chipGroup = findViewById(R.id.chipGroupStatus);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            String status = "Semua";
            if (id == R.id.chipAkanDatang) status = "Akan Datang";
            else if (id == R.id.chipSelesai) status = "Selesai";
            else if (id == R.id.chipDitunda) status = "Ditunda";
            viewModel.setStatusFilter(status);
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, FormActivity.class)));
    }

    private boolean etSearchHasValue() {
        TextInputEditText search = findViewById(R.id.etSearch);
        return search.getText() != null && !search.getText().toString().trim().isEmpty();
    }

    private void updateDashboard(java.util.List<Meeting> meetings) {
        int upcoming = 0;
        int done = 0;
        int pendingActions = 0;
        if (meetings != null) {
            for (Meeting meeting : meetings) {
                if ("Akan Datang".equals(meeting.getStatus())) upcoming++;
                if ("Selesai".equals(meeting.getStatus())) done++;
                if (meeting.getActionItems() != null) {
                    for (ActionItem item : meeting.getActionItems()) {
                        if (!item.isDone()) pendingActions++;
                    }
                }
            }
        }
        tvUpcomingCount.setText(String.valueOf(upcoming));
        tvDoneCount.setText(String.valueOf(done));
        tvPendingActionCount.setText(String.valueOf(pendingActions));
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
