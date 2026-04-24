package com.example.antrianbank.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.antrianbank.R;
import com.example.antrianbank.models.NotificationItem;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
    private List<NotificationItem> items;
    private OnNotifActionListener listener;

    public interface OnNotifActionListener {
        void onDelete(NotificationItem item, int position);
        void onClick(NotificationItem item);
    }

    public NotificationAdapter(List<NotificationItem> items, OnNotifActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvMessage.setText(item.getMessage());
        holder.badge.setVisibility(item.isRead() ? View.GONE : View.VISIBLE);
        
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        holder.tvTime.setText(sdf.format(new Date(item.getTimestamp())));

        // Indikator Warna
        String type = item.getType().toLowerCase();
        if (type.contains("panggil")) {
            holder.ivIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#F97316"))); // Orange
        } else if (type.contains("skip") || type.contains("lewati")) {
            holder.ivIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#EF4444"))); // Merah
        }

        // ✅ PERBAIKAN: Gunakan getAdapterPosition() agar kompatibel
        holder.btnDelete.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (listener != null && currentPos != RecyclerView.NO_POSITION) {
                listener.onDelete(items.get(currentPos), currentPos);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(item);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvTime;
        ImageView ivIcon;
        ImageButton btnDelete;
        View badge;
        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvNotifTitle);
            tvMessage = v.findViewById(R.id.tvNotifMessage);
            tvTime = v.findViewById(R.id.tvNotifTime);
            ivIcon = v.findViewById(R.id.ivNotifIcon);
            btnDelete = v.findViewById(R.id.btnDeleteNotif);
            badge = v.findViewById(R.id.unreadBadge);
        }
    }
}
