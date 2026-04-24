package com.example.antrianbank.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.antrianbank.R;
import com.example.antrianbank.models.RiwayatResponse.RiwayatItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    private final List<RiwayatItem> items = new ArrayList<>();

    public void tambahData(List<RiwayatItem> baru) {
        int start = items.size();
        items.addAll(baru);
        notifyItemRangeInserted(start, baru.size());
    }

    public void clearData() {
        items.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RiwayatItem item = items.get(position);
        
        holder.tvNoAntrianBesar.setText(String.format(Locale.US, "%03d", item.getNomorAntrian()));
        holder.tvLayanan.setText(item.getLayanan());
        holder.tvKeperluan.setText(item.getKeperluan());
        holder.tvTanggal.setText(item.getTanggal() + " • " + item.getJam());

        updateStatusChip(item.getStatus(), item.getStatusLabel(), holder.tvStatusChip);
    }

    private void updateStatusChip(String status, String label, TextView tvChip) {
        tvChip.setText(label);
        
        String bgColor;
        String textColor;
        String statusLower = status != null ? status.toLowerCase() : "";
        
        if (statusLower.contains("selesai")) {
            bgColor = "#DCFCE7"; // Hijau muda soft
            textColor = "#166534"; // Hijau tua
        } else if (statusLower.contains("batal")) {
            bgColor = "#FEE2E2"; // Merah muda soft
            textColor = "#991B1B"; // Merah tua
        } else if (statusLower.contains("skip") || statusLower.contains("lewat")) {
            bgColor = "#F3F4F6"; // Abu-abu muda
            textColor = "#374151"; // Abu-abu tua
        } else {
            bgColor = "#FEF3C7"; // Oranye muda soft
            textColor = "#92400E"; // Oranye tua
        }
        
        tvChip.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(bgColor)));
        tvChip.setTextColor(Color.parseColor(textColor));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoAntrianBesar, tvLayanan, tvKeperluan, tvTanggal, tvStatusChip;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoAntrianBesar = itemView.findViewById(R.id.tvNoAntrianBesar);
            tvLayanan = itemView.findViewById(R.id.tvLayanan);
            tvKeperluan = itemView.findViewById(R.id.tvKeperluan);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvStatusChip = itemView.findViewById(R.id.tvStatusChip);
        }
    }
}
