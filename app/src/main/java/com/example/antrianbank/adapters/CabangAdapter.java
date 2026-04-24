package com.example.antrianbank.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.antrianbank.R;
import com.example.antrianbank.models.Cabang;
import java.util.List;

public class CabangAdapter extends ArrayAdapter<Cabang> {
    public CabangAdapter(@NonNull Context context, @NonNull List<Cabang> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_location, parent, false);
        }

        Cabang cabang = getItem(position);
        TextView tvIndex = convertView.findViewById(R.id.tvIndex);
        TextView tvNama = convertView.findViewById(R.id.tvNamaCabang);
        TextView tvAlamat = convertView.findViewById(R.id.tvAlamatCabang);
        TextView tvJam = convertView.findViewById(R.id.tvJamOperasional);
        TextView tvStatus = convertView.findViewById(R.id.tvStatusTag);

        if (cabang != null) {
            tvIndex.setText(String.format("%03d", position + 1));
            tvNama.setText(cabang.getNama());
            tvAlamat.setText(cabang.getAlamat());
            
            if (cabang.getHariIni() != null) {
                tvJam.setText("Jam: " + cabang.getHariIni().getJamBuka() + " - " + cabang.getHariIni().getJamTutup());
            }

            if (cabang.isSedangBuka()) {
                tvStatus.setText("BUKA");
                tvStatus.setBackgroundResource(R.drawable.bg_chip_white); // Sesuaikan drawable Anda
                tvStatus.setTextColor(0xFF166534);
            } else {
                tvStatus.setText("TUTUP");
                tvStatus.setTextColor(0xFF991B1B);
            }
        }

        return convertView;
    }
}
