package com.example.catatanmeeting;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.catatanmeeting.data.AppDatabase;
import com.example.catatanmeeting.data.Meeting;
import com.example.catatanmeeting.util.NotificationHelper;

import java.util.List;
import java.util.concurrent.Executors;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        final Context appContext = context.getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Meeting> meetings = AppDatabase.getDatabase(appContext)
                    .meetingDao()
                    .getAllMeetingsSync();
            for (Meeting meeting : meetings) {
                NotificationHelper.scheduleReminder(appContext, meeting);
            }
        });
    }
}
