package com.example.catatanmeeting.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MeetingDao {

    @Query("SELECT * FROM meetings ORDER BY dateTime DESC")
    LiveData<List<Meeting>> getAllMeetings();

    @Query("SELECT * FROM meetings WHERE id = :id")
    Meeting getMeetingById(long id);

    @Query("SELECT * FROM meetings ORDER BY dateTime DESC")
    List<Meeting> getAllMeetingsSync();

    @Query("SELECT * FROM meetings WHERE id = :id")
    LiveData<Meeting> getMeetingByIdLive(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Meeting meeting);

    @Update
    void update(Meeting meeting);

    @Delete
    void delete(Meeting meeting);

    @Query("SELECT * FROM meetings WHERE " +
            "title LIKE '%' || :query || '%' OR " +
            "participants LIKE '%' || :query || '%' OR " +
            "discussionPoints LIKE '%' || :query || '%' " +
            "ORDER BY dateTime DESC")
    LiveData<List<Meeting>> search(String query);
}
