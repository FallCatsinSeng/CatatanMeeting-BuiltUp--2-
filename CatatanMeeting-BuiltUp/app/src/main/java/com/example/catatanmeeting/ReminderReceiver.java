package com.example.catatanmeeting;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.catatanmeeting.util.NotificationHelper;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        long meetingId = intent.getLongExtra("meeting_id", -1);
        String title = intent.getStringExtra("title");
        int minutes = intent.getIntExtra("minutes", 15);
        if (meetingId == -1) return;
        NotificationHelper.showReminderNotification(context, meetingId, title, minutes);
    }
}
