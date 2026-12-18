package com.samiti.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.samiti.app.R;
import com.samiti.app.models.CommitteeMember;
import java.util.ArrayList;
import java.util.List;

public class CommitteeAdapter extends RecyclerView.Adapter<CommitteeAdapter.ViewHolder> {

    private final List<CommitteeMember> items = new ArrayList<>();

    public void setItems(List<CommitteeMember> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_committee, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CommitteeMember m = items.get(position);
        Context ctx = holder.itemView.getContext();
        holder.tvName.setText(m.fullName);
        holder.tvDesignation.setText("पद: " + m.designation);
        String sub = (m.village != null ? m.village : "")
                + (m.mobileNumber != null && !m.mobileNumber.isEmpty() ? " • " + m.mobileNumber : "");
        holder.tvSub.setText(sub);
        Glide.with(ctx).load(m.photoUrl).placeholder(R.drawable.ic_person_placeholder).into(holder.ivPhoto);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvName, tvDesignation, tvSub;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvName = itemView.findViewById(R.id.tvName);
            tvDesignation = itemView.findViewById(R.id.tvDesignation);
            tvSub = itemView.findViewById(R.id.tvSub);
        }
    }
}
