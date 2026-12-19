package com.samiti.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.samiti.app.R;
import com.samiti.app.models.Meeting;
import java.util.ArrayList;
import java.util.List;

public class MeetingAdapter extends RecyclerView.Adapter<MeetingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Meeting item);
    }

    private final List<Meeting> items = new ArrayList<>();
    private OnItemClickListener listener;

    public MeetingAdapter() {}

    public MeetingAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Meeting> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_meeting, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Meeting m = items.get(position);
        holder.tvTitle.setText(m.title);
        holder.tvDateTimeVenue.setText(m.meetingDate + " • " + m.meetingTime + " • " + m.venue);
        holder.tvAgenda.setText(m.agenda);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(m);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDateTimeVenue, tvAgenda;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDateTimeVenue = itemView.findViewById(R.id.tvDateTimeVenue);
            tvAgenda = itemView.findViewById(R.id.tvAgenda);
        }
    }
}
