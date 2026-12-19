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
import com.samiti.app.models.GalleryItem;
import java.util.ArrayList;
import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {

    public interface OnPhotoClickListener {
        void onPhotoClick(GalleryItem item);
        void onPhotoLongClick(GalleryItem item);
    }

    private final List<GalleryItem> items = new ArrayList<>();
    private final OnPhotoClickListener listener;

    public GalleryAdapter(OnPhotoClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<GalleryItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gallery, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GalleryItem item = items.get(position);
        Context ctx = holder.itemView.getContext();
        holder.tvTitle.setText(item.title);
        holder.tvDate.setText(item.eventDate != null ? item.eventDate : "");
        Glide.with(ctx).load(item.imageUrl).placeholder(R.drawable.ic_person_placeholder).into(holder.ivPhoto);
        holder.itemView.setOnClickListener(v -> listener.onPhotoClick(item));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onPhotoLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvTitle, tvDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
