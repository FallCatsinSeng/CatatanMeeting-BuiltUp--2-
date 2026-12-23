package com.example.catatanmeeting.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.catatanmeeting.data.Meeting;
import com.example.catatanmeeting.data.MeetingRepository;

import java.util.ArrayList;
import java.util.List;

public class MeetingViewModel extends AndroidViewModel {

    private final MeetingRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> statusFilter = new MutableLiveData<>("Semua");
    private final MediatorLiveData<List<Meeting>> meetings = new MediatorLiveData<>();

    private LiveData<List<Meeting>> currentSource;

    public MeetingViewModel(@NonNull Application application) {
        super(application);
        repository = new MeetingRepository(application);
        rebuildSource();
    }

    private void rebuildSource() {
        if (currentSource != null) {
            meetings.removeSource(currentSource);
        }

        String query = searchQuery.getValue();
        if (query == null || query.trim().isEmpty()) {
            currentSource = repository.getAllMeetings();
        } else {
            currentSource = repository.search(query.trim());
        }

        meetings.addSource(currentSource, list -> {
            String status = statusFilter.getValue();
            if (status == null || "Semua".equals(status)) {
                meetings.setValue(list);
                return;
            }
            List<Meeting> filtered = new ArrayList<>();
            if (list != null) {
                for (Meeting m : list) {
                    if (status.equals(m.getStatus())) {
                        filtered.add(m);
                    }
                }
            }
            meetings.setValue(filtered);
        });
    }

    public LiveData<List<Meeting>> getMeetings() {
        return meetings;
    }

    public LiveData<Meeting> getMeetingByIdLive(long id) {
        return repository.getMeetingByIdLive(id);
    }

    public void setSearchQuery(String query) {
        String current = searchQuery.getValue();
        if (query == null) query = "";
        if (query.equals(current)) return;
        searchQuery.setValue(query);
        rebuildSource();
    }

    public void setStatusFilter(String status) {
        String current = statusFilter.getValue();
        if (status == null) status = "Semua";
        if (status.equals(current)) return;
        statusFilter.setValue(status);
        if (currentSource != null) {
            List<Meeting> list = currentSource.getValue();
            if (list == null) return;
            if ("Semua".equals(status)) {
                meetings.setValue(list);
            } else {
                List<Meeting> filtered = new ArrayList<>();
                for (Meeting m : list) {
                    if (status.equals(m.getStatus())) {
                        filtered.add(m);
                    }
                }
                meetings.setValue(filtered);
            }
        }
    }

    public void insert(Meeting meeting) {
        repository.insert(meeting);
    }

    public long insertAndGetId(Meeting meeting) {
        return repository.insertAndGetId(meeting);
    }

    public void update(Meeting meeting) {
        repository.update(meeting);
    }

    public void delete(Meeting meeting) {
        repository.delete(meeting);
    }

    public Meeting getMeetingById(long id) {
        return repository.getMeetingById(id);
    }
}
