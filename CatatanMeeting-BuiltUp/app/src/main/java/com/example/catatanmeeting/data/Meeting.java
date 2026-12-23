package com.example.catatanmeeting.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "meetings")
@TypeConverters(Converters.class)
public class Meeting {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private long dateTime;
    private String participants;
    private String discussionPoints;
    private String status;
    private List<ActionItem> actionItems;
    /** Menit sebelum meeting untuk reminder. 0 = tidak ada reminder */
    private int reminderMinutes;

    public Meeting() {
        this.actionItems = new ArrayList<>();
        this.status = "Akan Datang";
        this.dateTime = System.currentTimeMillis();
        this.title = "";
        this.participants = "";
        this.discussionPoints = "";
        this.reminderMinutes = 15;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getDateTime() { return dateTime; }
    public void setDateTime(long dateTime) { this.dateTime = dateTime; }

    public String getParticipants() { return participants; }
    public void setParticipants(String participants) { this.participants = participants; }

    public String getDiscussionPoints() { return discussionPoints; }
    public void setDiscussionPoints(String discussionPoints) { this.discussionPoints = discussionPoints; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<ActionItem> getActionItems() {
        if (actionItems == null) actionItems = new ArrayList<>();
        return actionItems;
    }

    public void setActionItems(List<ActionItem> actionItems) {
        this.actionItems = actionItems != null ? actionItems : new ArrayList<>();
    }

    public int getReminderMinutes() { return reminderMinutes; }
    public void setReminderMinutes(int reminderMinutes) { this.reminderMinutes = reminderMinutes; }
}
