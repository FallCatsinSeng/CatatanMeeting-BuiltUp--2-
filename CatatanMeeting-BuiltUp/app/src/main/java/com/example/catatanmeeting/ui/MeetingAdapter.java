package com.example.catatanmeeting.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.catatanmeeting.R;
import com.example.catatanmeeting.data.ActionItem;
import com.example.catatanmeeting.data.Meeting;
import com.google.android.material.chip.Chip;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MeetingAdapter extends RecyclerView.Adapter<MeetingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Meeting meeting);
    }

    private List<Meeting> meetings = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
    private int sortMode;

    public MeetingAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setMeetings(List<Meeting> list) {
        this.meetings = list != null ? new ArrayList<>(list) : new ArrayList<>();
        applySort();
        notifyDataSetChanged();
    }

    public void setSortMode(int sortMode) {
        this.sortMode = sortMode;
        applySort();
        notifyDataSetChanged();
    }

    private void applySort() {
        if (sortMode == 1) {
            Collections.sort(meetings, Comparator.comparingLong(Meeting::getDateTime));
        } else if (sortMode == 2) {
            Collections.sort(meetings, (a, b) -> {
                String left = a.getTitle() == null ? "" : a.getTitle();
                String right = b.getTitle() == null ? "" : b.getTitle();
                return left.compareToIgnoreCase(right);
            });
        } else {
            Collections.sort(meetings, (a, b) -> Long.compare(b.getDateTime(), a.getDateTime()));
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meeting, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Meeting m = meetings.get(position);
        holder.tvTitle.setText(m.getTitle());
        holder.tvDateTime.setText(dateFormat.format(new Date(m.getDateTime())));
        holder.tvParticipants.setText(
                m.getParticipants() == null || m.getParticipants().isEmpty()
                        ? "Peserta: -"
                        : "Peserta: " + m.getParticipants()
        );
        holder.chipStatus.setText(m.getStatus());
        applyStatusColor(holder.chipStatus, m.getStatus());

        List<ActionItem> items = m.getActionItems();
        if (items == null || items.isEmpty()) {
            holder.tvActionProgress.setVisibility(View.GONE);
        } else {
            int done = 0;
            for (ActionItem item : items) {
                if (item.isDone()) done++;
            }
            holder.tvActionProgress.setVisibility(View.VISIBLE);
            holder.tvActionProgress.setText("Action item: " + done + "/" + items.size() + " selesai");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(m);
        });
    }

    private void applyStatusColor(Chip chip, String status) {
        int bg;
        int text = Color.WHITE;
        if ("Selesai".equals(status)) {
            bg = Color.parseColor("#2E7D32"); // hijau
        } else if ("Ditunda".equals(status)) {
            bg = Color.parseColor("#F57C00"); // oranye
        } else {
            bg = Color.parseColor("#5C6BC0"); // biru-ungu (Akan Datang)
        }
        chip.setChipBackgroundColor(ColorStateList.valueOf(bg));
        chip.setTextColor(text);
    }

    @Override
    public int getItemCount() {
        return meetings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDateTime, tvParticipants, tvActionProgress;
        Chip chipStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvParticipants = itemView.findViewById(R.id.tvParticipants);
            tvActionProgress = itemView.findViewById(R.id.tvActionProgress);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }
    }
}
