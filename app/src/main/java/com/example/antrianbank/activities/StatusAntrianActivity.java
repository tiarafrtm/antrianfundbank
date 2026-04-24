package com.example.antrianbank.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.antrianbank.AntrianBankApp;
import com.example.antrianbank.R;
import com.example.antrianbank.databinding.ActivityStatusAntrianBinding;
import com.example.antrianbank.databinding.BottomSheetGenericBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.Cabang;
import com.example.antrianbank.models.StatusAntrianData;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatusAntrianActivity extends AppCompatActivity {

    private ActivityStatusAntrianBinding binding;
    private SessionManager session;
    private Handler pollingHandler;
    private Runnable pollingRunnable;
    private static final int POLLING_INTERVAL = 8000; 
    private String currentAntrianId = "";
    private boolean isModalShown = false;

    private final BroadcastReceiver realTimeUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (AntrianBankApp.ACTION_UPDATE_UI.equals(intent.getAction())) {
                ambilStatusAntrian();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatusAntrianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        session = SessionManager.getInstance(this);

        binding.layoutAntrianAktif.setVisibility(View.INVISIBLE);
        setupListeners();
        ambilStatusAntrian();
        startPolling();
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::ambilStatusAntrian);
        binding.btnKembaliCustom.setOnClickListener(v -> finish());
        binding.btnBatalkanAntrian.setOnClickListener(v -> konfirmasiBatal());
        binding.btnLihatTiketCetak.setOnClickListener(v -> startActivity(new Intent(this, TiketActivity.class)));
        binding.btnActionState.setOnClickListener(v -> finish());
        
        // SINKRONISASI CABANG: Klik nama cabang untuk info operasional
        binding.tvNamaCabang.setOnClickListener(v -> showCabangSheet());
    }

    private void showCabangSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        BottomSheetGenericBinding sheetBinding = BottomSheetGenericBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());
        
        sheetBinding.tvSheetTitle.setText("Lokasi Cabang");
        sheetBinding.tvSheetSubtitle.setText("Menyinkronkan status operasional...");
        sheetBinding.rvSelection.setLayoutManager(new LinearLayoutManager(this));

        ApiConfig.getApiService().getCabang(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JsonElement dataElement = response.body().getData();
                        List<Cabang> listFull = new ArrayList<>();
                        if (dataElement.isJsonObject()) {
                            JsonObject obj = dataElement.getAsJsonObject();
                            if (obj.has("cabang")) listFull = new Gson().fromJson(obj.get("cabang"), new TypeToken<List<Cabang>>(){}.getType());
                        } else if (dataElement.isJsonArray()) {
                            listFull = new Gson().fromJson(dataElement, new TypeToken<List<Cabang>>(){}.getType());
                        }
                        if (!listFull.isEmpty()) sinkronkanStatusCabang(listFull, sheetBinding);
                    } catch (Exception e) { Log.e("API", "Error parse", e); }
                }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {}
        });
        dialog.show();
    }

    private void sinkronkanStatusCabang(List<Cabang> list, BottomSheetGenericBinding sheetBinding) {
        AtomicInteger counter = new AtomicInteger(0);
        for (Cabang c : list) {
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
                                
                                String bukaClean = buka.length() >= 5 ? buka.substring(0, 5) : buka;
                                String tutupClean = tutup.length() >= 5 ? tutup.substring(0, 5) : tutup;
                                
                                c.setHariIni(new Cabang.JamOperasional(bukaClean, tutupClean));
                                c.setSedangBuka(checkIsBukaManual(bukaClean, tutupClean));
                            }
                        } catch (Exception ignored) {}
                    }
                    if (counter.incrementAndGet() == list.size()) {
                        runOnUiThread(() -> {
                            sheetBinding.tvSheetSubtitle.setText("Informasi operasional kantor cabang");
                            sheetBinding.rvSelection.setAdapter(new InfoCabangAdapter(list));
                        });
                    }
                }
                @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (counter.incrementAndGet() == list.size()) {
                        runOnUiThread(() -> {
                            sheetBinding.tvSheetSubtitle.setText("Informasi operasional kantor cabang");
                            sheetBinding.rvSelection.setAdapter(new InfoCabangAdapter(list));
                        });
                    }
                }
            });
        }
    }

    private boolean checkIsBukaManual(String openStr, String closeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String nowStr = sdf.format(new Date());
            Date now = sdf.parse(nowStr);
            Date open = sdf.parse(openStr);
            Date close = sdf.parse(closeStr);
            if (close.before(open)) return !now.before(open) || now.before(close);
            return !now.before(open) && now.before(close);
        } catch (Exception e) { return false; }
    }

    private void startPolling() {
        if (pollingHandler == null) pollingHandler = new Handler(Looper.getMainLooper());
        if (pollingRunnable == null) {
            pollingRunnable = new Runnable() {
                @Override public void run() { ambilStatusAntrian(); pollingHandler.postDelayed(this, POLLING_INTERVAL); }
            };
        }
        pollingHandler.removeCallbacks(pollingRunnable);
        pollingHandler.postDelayed(pollingRunnable, POLLING_INTERVAL);
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(AntrianBankApp.ACTION_UPDATE_UI);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(realTimeUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(realTimeUpdateReceiver, filter);
        ambilStatusAntrian();
        startPolling();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(realTimeUpdateReceiver);
        if (pollingHandler != null) pollingHandler.removeCallbacks(pollingRunnable);
    }

    private void ambilStatusAntrian() {
        ApiConfig.getApiService().getStatusAntrian(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (binding.swipeRefresh != null) binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        StatusAntrianData data = new Gson().fromJson(response.body().getData(), StatusAntrianData.class);
                        updateUI(data);
                    } catch (Exception e) { if (!isFinishing()) finish(); }
                }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) { if (binding.swipeRefresh != null) binding.swipeRefresh.setRefreshing(false); }
        });
    }

    private void updateUI(StatusAntrianData data) {
        if (data == null || data.getAntrian() == null) return;
        currentAntrianId = data.getAntrian().getId();
        String status = data.getAntrian().getStatus().toLowerCase();
        
        binding.tvNomorAntrian.setText(String.format("%03d", data.getAntrian().getNomorAntrian()));
        binding.tvLayanan.setText(data.getAntrian().getLayanan());
        binding.tvNamaCabang.setText(data.getAntrian().getKeperluan());

        if (status.equals("dipanggil") || status.equals("proses")) {
            showState("layoutStateLain");
            binding.layoutEstimasiGroup.setVisibility(View.GONE); 
            binding.tvEmojiState.setText("✅");
            binding.tvJudulState.setText("SEDANG DILAYANI");
            binding.tvJudulState.setTextColor(ContextCompat.getColor(this, R.color.orange_primary));
            String loket = data.getAntrian().getLoketNumber();
            binding.tvPesanState.setText("Silakan menuju ke LOKET " + (loket != null ? loket : "-") + " sekarang.");
            if (!isModalShown && status.equals("dipanggil")) {
                isModalShown = true;
                new AlertDialog.Builder(this).setTitle("🔔 Panggilan").setMessage("Silakan ke Loket " + loket).setPositiveButton("OK", null).show();
            }
        } else {
            showState("layoutAntrianAktif");
            binding.layoutEstimasiGroup.setVisibility(View.VISIBLE);
            binding.tvPosisi.setText("ke-" + data.getPosisi());
            binding.tvSisaAntrian.setText(Math.max(0, data.getPosisi() - 1) + " orang");
            binding.tvEstimasi.setText(data.getEstimasiLabel());
        }
    }

    private void showState(String layoutId) {
        binding.layoutAntrianAktif.setVisibility(layoutId.equals("layoutAntrianAktif") ? View.VISIBLE : View.GONE);
        binding.layoutStateLain.setVisibility(layoutId.equals("layoutStateLain") ? View.VISIBLE : View.GONE);
    }

    private void konfirmasiBatal() {
        new AlertDialog.Builder(this).setTitle("Batalkan Antrean").setMessage("Yakin?")
                .setPositiveButton("Ya", (d, w) -> ApiConfig.getApiService().batalAntrian(session.getBearerToken(), currentAntrianId).enqueue(new Callback<ApiResponse>() {
                    @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) { finish(); }
                    @Override public void onFailure(Call<ApiResponse> call, Throwable t) {}
                })).setNegativeButton("Tidak", null).show();
    }

    private class InfoCabangAdapter extends RecyclerView.Adapter<InfoCabangAdapter.ViewHolder> {
        private List<Cabang> items;
        InfoCabangAdapter(List<Cabang> items) { this.items = items; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) { return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_location, p, false)); }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            Cabang c = items.get(p);
            h.index.setText(String.format("%02d", p + 1));
            h.nama.setText(c.getNama()); h.alamat.setText(c.getAlamat());
            if (c.getHariIni() != null) h.jam.setText(c.getHariIni().getJamBuka() + " - " + c.getHariIni().getJamTutup());
            if (c.isSedangBuka()) { h.status.setText("BUKA"); h.status.setTextColor(Color.parseColor("#166534")); h.status.setBackgroundResource(R.drawable.bg_chip_white); }
            else { h.status.setText("TUTUP"); h.status.setTextColor(Color.parseColor("#991B1B")); h.status.setBackgroundResource(R.drawable.bg_chip_red_soft); }
        }
        @Override public int getItemCount() { return items.size(); }
        class ViewHolder extends RecyclerView.ViewHolder { TextView index, nama, alamat, jam, status; ViewHolder(View v) { super(v); index = v.findViewById(R.id.tvIndex); nama = v.findViewById(R.id.tvNamaCabang); alamat = v.findViewById(R.id.tvAlamatCabang); jam = v.findViewById(R.id.tvJamOperasional); status = v.findViewById(R.id.tvStatusTag); } }
    }
}
