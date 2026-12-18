package com.samiti.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import java.util.ArrayList;
import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    public interface OnMemberClickListener {
        void onMemberClick(Member member);
    }

    private final List<Member> items = new ArrayList<>();
    private final OnMemberClickListener listener;

    public MemberAdapter(OnMemberClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Member> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Member m = items.get(position);
        Context ctx = holder.itemView.getContext();
        holder.tvName.setText(m.fullName);
        holder.tvSubInfo.setText(m.village + " • " + m.mobileNumber);
        holder.tvMembershipNo.setText(m.membershipNumber != null ? m.membershipNumber : "—");
        holder.tvStatus.setText(m.status);

        int colorRes = R.color.status_pending;
        if ("APPROVED".equals(m.status)) colorRes = R.color.status_approved;
        else if ("REJECTED".equals(m.status)) colorRes = R.color.status_rejected;
        else if ("SUSPENDED".equals(m.status)) colorRes = R.color.status_suspended;
        holder.tvStatus.getBackground().setTint(ContextCompat.getColor(ctx, colorRes));

        Glide.with(ctx)
                .load(m.photoUrl)
                .placeholder(R.drawable.ic_person_placeholder)
                .into(holder.ivPhoto);

        holder.itemView.setOnClickListener(v -> listener.onMemberClick(m));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvName, tvSubInfo, tvMembershipNo, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvName = itemView.findViewById(R.id.tvName);
            tvSubInfo = itemView.findViewById(R.id.tvSubInfo);
            tvMembershipNo = itemView.findViewById(R.id.tvMembershipNo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
