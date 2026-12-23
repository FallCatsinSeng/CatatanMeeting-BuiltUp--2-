package com.example.catatanmeeting.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MeetingRepository {

    private final MeetingDao meetingDao;
    private final LiveData<List<Meeting>> allMeetings;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MeetingRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        meetingDao = db.meetingDao();
        allMeetings = meetingDao.getAllMeetings();
    }

    public LiveData<List<Meeting>> getAllMeetings() {
        return allMeetings;
    }

    public LiveData<List<Meeting>> search(String query) {
        return meetingDao.search(query);
    }

    public LiveData<Meeting> getMeetingByIdLive(long id) {
        return meetingDao.getMeetingByIdLive(id);
    }

    public void insert(Meeting meeting) {
        executor.execute(() -> meetingDao.insert(meeting));
    }

    /** Insert and return the generated id (blocking, call from background). */
    public long insertAndGetId(Meeting meeting) {
        try {
            Future<Long> future = executor.submit(() -> meetingDao.insert(meeting));
            return future.get();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public void update(Meeting meeting) {
        executor.execute(() -> meetingDao.update(meeting));
    }

    public void delete(Meeting meeting) {
        executor.execute(() -> meetingDao.delete(meeting));
    }

    public Meeting getMeetingById(long id) {
        try {
            return executor.submit(() -> meetingDao.getMeetingById(id)).get();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
