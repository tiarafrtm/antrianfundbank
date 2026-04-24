package com.example.antrianbank.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.antrianbank.R;
import com.example.antrianbank.databinding.ActivityPilihLayananBinding;
import com.example.antrianbank.databinding.BottomSheetGenericBinding;
import com.example.antrianbank.models.AmbilAntrianRequest;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.Cabang;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.LayananConstants;
import com.example.antrianbank.utils.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.onesignal.OneSignal;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PilihLayananActivity extends AppCompatActivity {

    public static final String EXTRA_LAYANAN = "layanan";
    
    private ActivityPilihLayananBinding binding;
    private SessionManager session;
    
    private List<Cabang> listCabangFull = new ArrayList<>();
    private List<Cabang> listCabangBuka = new ArrayList<>();
    private int selectedCabangId = -1;
    private String selectedLayanan = "";
    private String selectedKeperluan = "";
    private boolean isProcessing = false;
    private boolean isSyncing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPilihLayananBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = SessionManager.getInstance(this);

        setupListeners();
        muatDataCabang();
        updateButtonState();
    }

    private void muatDataCabang() {
        isSyncing = true;
        binding.tvNamaCabangSelected.setText("Sinkronisasi status cabang...");
        binding.tvNamaCabangSelected.setTextColor(Color.parseColor("#F97316"));

        ApiConfig.getApiService().getCabang(session.getBearerToken())
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                JsonElement data = response.body().getData();
                                if (data.isJsonObject()) {
                                    JsonObject obj = data.getAsJsonObject();
                                    if (obj.has("cabang")) {
                                        listCabangFull = new Gson().fromJson(obj.get("cabang"), new TypeToken<List<Cabang>>(){}.getType());
                                    }
                                } else if (data.isJsonArray()) {
                                    listCabangFull = new Gson().fromJson(data, new TypeToken<List<Cabang>>(){}.getType());
                                }
                                
                                if (!listCabangFull.isEmpty()) {
                                    sinkronkanStatusSemuaCabang();
                                } else {
                                    isSyncing = false;
                                    binding.tvNamaCabangSelected.setText("Data cabang tidak tersedia");
                                }
                            } catch (Exception e) { 
                                e.printStackTrace(); 
                                isSyncing = false;
                                binding.tvNamaCabangSelected.setText("Pilih Lokasi Cabang");
                            }
                        } else {
                            isSyncing = false;
                            binding.tvNamaCabangSelected.setText("Gagal memuat cabang");
                        }
                    }
                    @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
                        isSyncing = false;
                        binding.tvNamaCabangSelected.setText("Koneksi bermasalah");
                    }
                });
    }

    private void sinkronkanStatusSemuaCabang() {
        listCabangBuka.clear();
        AtomicInteger counter = new AtomicInteger(0);
        
        for (Cabang c : listCabangFull) {
            ApiConfig.getApiService().getJadwalOperasional(c.getId()).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            JsonObject data = response.body().getData().getAsJsonObject();
                            JsonElement hariIniEl = data.get("hari_ini");
                            
                            if (hariIniEl != null && !hariIniEl.isJsonNull()) {
                                JsonObject hariIni = hariIniEl.getAsJsonObject();
                                String buka = hariIni.get("jam_buka").getAsString();
                                String tutup = hariIni.get("jam_tutup").getAsString();
                                
                                if (checkIsBukaManual(buka, tutup)) {
                                    listCabangBuka.add(c);
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                    if (counter.incrementAndGet() == listCabangFull.size()) {
                        isSyncing = false;
                        runOnUiThread(() -> updateSyncUI());
                    }
                }
                @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (counter.incrementAndGet() == listCabangFull.size()) {
                        isSyncing = false;
                        runOnUiThread(() -> updateSyncUI());
                    }
                }
            });
        }
    }

    private void updateSyncUI() {
        if (listCabangBuka.isEmpty()) {
            binding.tvNamaCabangSelected.setText("Maaf, seluruh cabang saat ini TUTUP");
            binding.tvNamaCabangSelected.setTextColor(Color.parseColor("#991B1B"));
        } else {
            binding.tvNamaCabangSelected.setText("Pilih Lokasi Cabang");
            binding.tvNamaCabangSelected.setTextColor(Color.parseColor("#9CA3AF"));
        }
    }

    private boolean checkIsBukaManual(String openStr, String closeStr) {
        if (openStr == null || closeStr == null) return false;
        try {
            if (openStr.length() > 5) openStr = openStr.substring(0, 5);
            if (closeStr.length() > 5) closeStr = closeStr.substring(0, 5);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String nowStr = sdf.format(new Date());
            Date now = sdf.parse(nowStr);
            Date open = sdf.parse(openStr);
            Date close = sdf.parse(closeStr);

            if (closeStr.equals("00:00") || closeStr.equals("24:00") || closeStr.equals("23:59")) {
                return !now.before(open);
            }
            if (close.before(open)) {
                return !now.before(open) || now.before(close);
            }
            return !now.before(open) && now.before(close);
        } catch (Exception e) { return false; }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.cardPilihCabang.setOnClickListener(v -> showBottomSheetCabang());
        binding.cardPilihLayanan.setOnClickListener(v -> showBottomSheetLayanan());
        binding.cardPilihKeperluan.setOnClickListener(v -> {
            if (!selectedLayanan.isEmpty()) showBottomSheetKeperluan();
            else Toast.makeText(this, "Pilih layanan terlebih dahulu", Toast.LENGTH_SHORT).show();
        });

        binding.btnAmbilAntrian.setOnClickListener(v -> {
            if (!isProcessing && isDataValid()) ambilAntrian();
        });
    }

    private void showBottomSheetCabang() {
        if (isSyncing) {
            Toast.makeText(this, "Mohon tunggu, sedang menyinkronkan status...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (listCabangBuka.isEmpty()) {
            Toast.makeText(this, "Maaf, seluruh cabang sedang tutup saat ini.", Toast.LENGTH_LONG).show();
            return;
        }

        showGenericSheet("Pilih Cabang", "Hanya menampilkan cabang yang tersedia", listCabangBuka, (item, pos) -> {
            Cabang c = (Cabang) item;
            selectedCabangId = c.getId();
            binding.tvNamaCabangSelected.setText(c.getNama());
            binding.tvNamaCabangSelected.setTextColor(Color.BLACK);
            binding.iconLocationSelected.setImageTintList(ContextCompat.getColorStateList(this, R.color.orange_primary));
            updateButtonState();
        });
    }

    private void showBottomSheetLayanan() {
        List<String> layanan = new ArrayList<>();
        layanan.add("Teller");
        layanan.add("Customer Service");

        showGenericSheet("Pilih Layanan", "Pilih jenis bantuan yang Anda butuhkan", layanan, (item, pos) -> {
            selectedLayanan = (String) item;
            binding.tvLayananSelected.setText(selectedLayanan);
            binding.tvLayananSelected.setTextColor(Color.BLACK);
            int iconRes = selectedLayanan.equals("Teller") ? R.drawable.ic_teller : R.drawable.ic_cs;
            binding.iconLayananSelected.setImageResource(iconRes);
            binding.iconLayananSelected.setImageTintList(ContextCompat.getColorStateList(this, R.color.orange_primary));
            
            selectedKeperluan = "";
            binding.tvKeperluanSelected.setText("Pilih Detail Keperluan");
            binding.tvKeperluanSelected.setTextColor(Color.parseColor("#9CA3AF"));
            binding.iconKeperluanSelected.setImageResource(iconRes);
            binding.iconKeperluanSelected.setImageTintList(ContextCompat.getColorStateList(this, R.color.text_tertiary));
            updateButtonState();
        });
    }

    private void showBottomSheetKeperluan() {
        String queryLayanan = selectedLayanan.toLowerCase().contains("customer") ? "cs" : "teller";
        List<String> options = LayananConstants.getKeperluanOptions(queryLayanan);
        showGenericSheet("Tujuan Kedatangan", "Apa keperluan Anda hari ini?", options, (item, pos) -> {
            selectedKeperluan = (String) item;
            binding.tvKeperluanSelected.setText(selectedKeperluan);
            binding.tvKeperluanSelected.setTextColor(Color.BLACK);
            binding.iconKeperluanSelected.setImageResource(getKeperluanIcon(selectedKeperluan));
            binding.iconKeperluanSelected.setImageTintList(ContextCompat.getColorStateList(this, R.color.orange_primary));
            updateButtonState();
        });
    }

    private int getKeperluanIcon(String text) {
        String label = text.toLowerCase();
        
        // Cek Layanan Utama (Agar ikon di daftar pilihan tidak sama)
        if (label.equals("teller")) return R.drawable.ic_teller;
        if (label.equals("customer service") || label.equals("cs")) return R.drawable.ic_cs;
        
        // Cek Keperluan Spesifik
        if (label.contains("setor") || label.contains("tarik")) return R.drawable.ic_money;
        if (label.contains("transfer")) return R.drawable.ic_transfer;
        if (label.contains("bayar") || label.contains("pembayaran")) return R.drawable.ic_payment;
        if (label.contains("rekening") || label.contains("kartu") || label.contains("atm")) return R.drawable.ic_card;
        if (label.contains("produk") || label.contains("digital")) return R.drawable.ic_help;
        if (label.contains("konsultasi")) return R.drawable.ic_person;
        
        return selectedLayanan.equalsIgnoreCase("teller") ? R.drawable.ic_teller : R.drawable.ic_cs;
    }

    private void showGenericSheet(String title, String subtitle, List<?> data, OnItemSelectedListener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        BottomSheetGenericBinding sheetBinding = BottomSheetGenericBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());
        sheetBinding.tvSheetTitle.setText(title);
        sheetBinding.tvSheetSubtitle.setText(subtitle);
        sheetBinding.rvSelection.setLayoutManager(new LinearLayoutManager(this));
        sheetBinding.rvSelection.setAdapter(new SelectionAdapter(data, (item, pos) -> {
            listener.onSelected(item, pos);
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void ambilAntrian() {
        setLoading(true);
        String token = session.getBearerToken();
        String playerId = "";
        try { playerId = OneSignal.getUser().getPushSubscription().getId(); } catch (Exception e) {}
        String apiLayanan = selectedLayanan.toLowerCase().contains("customer") ? "CS" : "Teller";
        AmbilAntrianRequest request = new AmbilAntrianRequest(selectedCabangId, apiLayanan, selectedKeperluan, playerId);
        ApiConfig.getApiService().ambilAntrian(token, request).enqueue(new Callback<ApiResponse>() {
            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(PilihLayananActivity.this, "Antrean berhasil diambil!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(PilihLayananActivity.this, HomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String msg = (response.body() != null) ? response.body().getMessage() : "Gagal mengambil antrean";
                    Toast.makeText(PilihLayananActivity.this, "Gagal: " + msg, Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) { setLoading(false); Toast.makeText(PilihLayananActivity.this, "Koneksi bermasalah", Toast.LENGTH_SHORT).show(); }
        });
    }

    private void setLoading(boolean loading) { isProcessing = loading; binding.btnAmbilAntrian.setText(loading ? "" : "Ambil Nomor Antrean"); binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE); }
    private boolean isDataValid() { return selectedCabangId != -1 && !selectedLayanan.isEmpty() && !selectedKeperluan.isEmpty(); }
    private void updateButtonState() { boolean valid = isDataValid(); binding.btnAmbilAntrian.setEnabled(valid); binding.btnAmbilAntrian.setAlpha(valid ? 1.0f : 0.5f); }

    private class SelectionAdapter extends RecyclerView.Adapter<SelectionAdapter.ViewHolder> {
        private List<?> items;
        private OnItemSelectedListener listener;
        SelectionAdapter(List<?> items, OnItemSelectedListener listener) { this.items = items; this.listener = listener; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) { return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_selection, p, false)); }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            Object item = items.get(p);
            if (item instanceof Cabang) {
                Cabang c = (Cabang) item;
                h.title.setText(c.getNama());
                h.subtitle.setText(c.getAlamat());
                h.icon.setImageResource(R.drawable.ic_location);
            } else {
                String text = item.toString();
                h.title.setText(text);
                h.subtitle.setText("Klik untuk memilih");
                
                // ✅ PERBAIKAN: Gunakan fungsi getKeperluanIcon agar ikon Teller dan CS berbeda di daftar
                h.icon.setImageResource(getKeperluanIcon(text));
                h.icon.setImageTintList(ContextCompat.getColorStateList(PilihLayananActivity.this, R.color.orange_primary));
            }
            h.itemView.setOnClickListener(v -> listener.onSelected(item, p));
        }
        @Override public int getItemCount() { return items.size(); }
        class ViewHolder extends RecyclerView.ViewHolder { TextView title, subtitle; ImageView icon; ViewHolder(View v) { super(v); title = v.findViewById(R.id.itemTitle); subtitle = v.findViewById(R.id.itemSubtitle); icon = v.findViewById(R.id.itemIcon); } }
    }
    interface OnItemSelectedListener { void onSelected(Object item, int pos); }
}
