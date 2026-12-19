package com.samiti.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.samiti.app.R;
import com.samiti.app.models.FinanceRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FinanceAdapter extends RecyclerView.Adapter<FinanceAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(FinanceRecord item);
    }

    private final List<FinanceRecord> items = new ArrayList<>();
    private OnItemClickListener listener;

    public FinanceAdapter() {}

    public FinanceAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<FinanceRecord> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_finance, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FinanceRecord r = items.get(position);
        Context ctx = holder.itemView.getContext();
        boolean isChanda = "CHANDA".equals(r.recordType);
        holder.tvTitle.setText(r.title);
        String person = (r.personName != null && !r.personName.isEmpty()) ? r.personName + " • " : "";
        holder.tvSub.setText((isChanda ? "चंदा (Chanda) • " : "खर्च (Kharch) • ") + person + r.recordDate);
        holder.tvAmount.setText(String.format(Locale.US, "%s₹%.0f", isChanda ? "+" : "-", r.amount));
        holder.tvAmount.setTextColor(ContextCompat.getColor(ctx,
                isChanda ? R.color.status_approved : R.color.status_rejected));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSub, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSub = itemView.findViewById(R.id.tvSub);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
