package com.example.antrianbank.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.antrianbank.AntrianBankApp;
import com.example.antrianbank.R;
import com.example.antrianbank.adapters.BannerAdapter;
import com.example.antrianbank.databinding.ActivityHomeBinding;
import com.example.antrianbank.databinding.BottomSheetGenericBinding;
import com.example.antrianbank.databinding.LayoutHelpSheetBinding;
import com.example.antrianbank.databinding.LayoutNotificationsSheetBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.Cabang;
import com.example.antrianbank.models.NotificationItem;
import com.example.antrianbank.models.StatusAntrianData;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.NotificationHelper;
import com.example.antrianbank.utils.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private SessionManager session;
    private String currentAntrianId = null;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable bannerRunnable;
    
    // ✅ POLLING STATUS ANTREAN
    private Handler statusPollingHandler = new Handler(Looper.getMainLooper());
    private Runnable statusPollingRunnable;
    private static final int POLLING_INTERVAL = 8000; 

    private long startTime = 0;
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (startTime > 0) {
                long millis = System.currentTimeMillis() - startTime;
                int seconds = (int) (millis / 1000);
                binding.tvTimerHome.setText(String.format("Durasi Menunggu: %02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60));
                handler.postDelayed(this, 1000);
            }
        }
    };

    private final BroadcastReceiver realTimeUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (AntrianBankApp.ACTION_UPDATE_UI.equals(intent.getAction())) {
                ambilStatusAntrianAktif();
                checkNotificationBadge(); // ✅ Refresh badge instan saat notif masuk
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        session = SessionManager.getInstance(this);

        setupUI();
        setupBanner();
        checkNotificationBadge();
        ambilStatusAntrianAktif();

        if (getIntent().getBooleanExtra("OPEN_NOTIF", false)) {
            showNotificationsSheet();
        }

        binding.swipeRefresh.setOnRefreshListener(this::ambilStatusAntrianAktif);
        binding.btnNotifikasi.setOnClickListener(v -> showNotificationsSheet());
        binding.btnProfil.setOnClickListener(v -> startActivity(new Intent(this, ProfilActivity.class)));
        binding.cardAmbilAntrian.setOnClickListener(v -> startActivity(new Intent(this, PilihLayananActivity.class)));
        binding.cardRiwayatAntrian.setOnClickListener(v -> startActivity(new Intent(this, RiwayatActivity.class)));
        binding.btnTiketAntrianHome.setOnClickListener(v -> startActivity(new Intent(this, TiketActivity.class)));
        binding.btnBatalkanAntrianHome.setOnClickListener(v -> { if (currentAntrianId != null) konfirmasiBatal(); });

        binding.cardLokasiAtm.setOnClickListener(v -> showCabangSheet());
        binding.cardBantuan.setOnClickListener(v -> showHelpSheet());
    }

    private void setupUI() {
        binding.tvSapaan.setText(session.getUserNama() + "! 👋");
        binding.tvTanggal.setText(new SimpleDateFormat("EEEE, dd MMM yyyy", new Locale("id", "ID")).format(new Date()));
    }

    private void setupBanner() {
        List<Integer> banners = Arrays.asList(R.drawable.banner1, R.drawable.banner2);
        binding.viewPagerBanner.setAdapter(new BannerAdapter(banners));
        new TabLayoutMediator(binding.tabIndicator, binding.viewPagerBanner, (tab, position) -> {}).attach();
        bannerRunnable = () -> {
            if (binding.viewPagerBanner != null) {
                binding.viewPagerBanner.setCurrentItem((binding.viewPagerBanner.getCurrentItem() + 1) % banners.size(), true);
                handler.postDelayed(bannerRunnable, 4000);
            }
        };
    }

    private void ambilStatusAntrianAktif() {
        ApiConfig.getApiService().getStatusAntrian(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        StatusAntrianData data = new Gson().fromJson(response.body().getData(), StatusAntrianData.class);
                        if (data != null && data.getAntrian() != null && !data.isSelesai() && !data.isTerlewati()) {
                            updateUIStatus(data);
                            startPollingStatus();
                            checkNotificationBadge(); // ✅ Sekaligus cek badge
                        } else {
                            showEmptyState();
                            stopPollingStatus();
                            checkNotificationBadge();
                        }
                    } catch (Exception e) { showEmptyState(); stopPollingStatus(); }
                } else { showEmptyState(); stopPollingStatus(); }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                showEmptyState();
            }
        });
    }

    private void startPollingStatus() {
        stopPollingStatus();
        statusPollingRunnable = new Runnable() {
            @Override public void run() {
                ambilStatusAntrianAktif();
                statusPollingHandler.postDelayed(this, POLLING_INTERVAL);
            }
        };
        statusPollingHandler.postDelayed(statusPollingRunnable, POLLING_INTERVAL);
    }

    private void stopPollingStatus() {
        if (statusPollingRunnable != null) statusPollingHandler.removeCallbacks(statusPollingRunnable);
    }

    private void updateUIStatus(StatusAntrianData data) {
        currentAntrianId = data.getAntrian().getId();
        binding.layoutAntrianAktifHome.setVisibility(View.VISIBLE);
        binding.layoutLayananPerbankan.setVisibility(View.GONE);
        
        binding.tvNomorAntrianHome.setText(String.format("%03d", data.getAntrian().getNomorAntrian()));
        binding.tvLayananHome.setText(data.getAntrian().getLayanan());
        
        String status = data.getAntrian().getStatus().toLowerCase();
        
        if (status.equals("dipanggil") || status.equals("proses")) {
            binding.tvPosisiHome.setText("-");
            binding.tvSisaAntrianHome.setText("-");
            binding.tvEstimasiHome.setText("-");
            binding.tvHeaderAntrianHome.setText("GILIRAN ANDA!");
            binding.tvHeaderAntrianHome.setTextColor(ContextCompat.getColor(this, R.color.orange_primary));
            String loket = data.getAntrian().getLoketNumber();
            binding.tvSedangDilayaniHome.setText("SILAKAN MENUJU KE LOKET " + (loket != null ? loket : "1"));
            binding.tvSedangDilayaniHome.setTextColor(ContextCompat.getColor(this, R.color.orange_primary));
            binding.tvSedangDilayaniHome.setTextSize(14f);
            startTime = 0;
            handler.removeCallbacks(timerRunnable);
            binding.tvTimerHome.setText("Petugas sudah siap melayani Anda");
            binding.tvTimerHome.setTextColor(Color.parseColor("#166534"));
        } else {
            binding.tvPosisiHome.setText(String.valueOf(data.getPosisi()));
            binding.tvSisaAntrianHome.setText(String.valueOf(Math.max(0, data.getPosisi() - 1)));
            binding.tvEstimasiHome.setText(data.getEstimasiLabel().replace(" ", "\n"));
            binding.tvHeaderAntrianHome.setText("ANTREAN AKTIF");
            binding.tvHeaderAntrianHome.setTextColor(Color.parseColor("#64748B"));
            binding.tvSedangDilayaniHome.setText("Menunggu panggilan loket...");
            binding.tvSedangDilayaniHome.setTextColor(Color.parseColor("#94A3B8"));
            binding.tvSedangDilayaniHome.setTextSize(12f);
            binding.tvTimerHome.setTextColor(ContextCompat.getColor(this, R.color.orange_primary));
            if (startTime == 0) {
                startTime = System.currentTimeMillis();
                handler.post(timerRunnable);
            }
        }
    }

    private void showEmptyState() {
        currentAntrianId = null;
        startTime = 0;
        handler.removeCallbacks(timerRunnable);
        binding.layoutAntrianAktifHome.setVisibility(View.GONE);
        binding.layoutLayananPerbankan.setVisibility(View.VISIBLE);
    }

    private void konfirmasiBatal() {
        new AlertDialog.Builder(this)
                .setTitle("Batalkan Antrean")
                .setMessage("Apakah Anda yakin ingin membatalkan antrean ini?")
                .setPositiveButton("Ya, Batal", (dialog, which) -> {
                    ApiConfig.getApiService().batalAntrian(session.getBearerToken(), currentAntrianId).enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(HomeActivity.this, "Antrean dibatalkan", Toast.LENGTH_SHORT).show();
                                showEmptyState();
                                stopPollingStatus();
                            }
                        }
                        @Override public void onFailure(Call<ApiResponse> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Kembali", null).show();
    }

    private void checkNotificationBadge() {
        NotificationHelper helper = new NotificationHelper(this);
        int unread = helper.getUnreadCount();
        binding.notifBadge.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
    }

    private void showNotificationsSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        LayoutNotificationsSheetBinding sheetBinding = LayoutNotificationsSheetBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());
        NotificationHelper helper = new NotificationHelper(this);
        List<NotificationItem> items = helper.getNotifications();
        if (items.isEmpty()) {
            sheetBinding.layoutEmptyNotif.setVisibility(View.VISIBLE);
            sheetBinding.rvNotifications.setVisibility(View.GONE);
        } else {
            sheetBinding.layoutEmptyNotif.setVisibility(View.GONE);
            sheetBinding.rvNotifications.setVisibility(View.VISIBLE);
            sheetBinding.rvNotifications.setLayoutManager(new LinearLayoutManager(this));
            SelectionAdapter adapter = new SelectionAdapter(items, (item, pos) -> dialog.dismiss());
            sheetBinding.rvNotifications.setAdapter(adapter);
            new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
                @Override public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder t) { return false; }
                @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                    int pos = vh.getAdapterPosition();
                    helper.deleteNotification(pos);
                    items.remove(pos);
                    adapter.notifyItemRemoved(pos);
                    if (items.isEmpty()) { sheetBinding.layoutEmptyNotif.setVisibility(View.VISIBLE); sheetBinding.rvNotifications.setVisibility(View.GONE); }
                    checkNotificationBadge();
                    ((AntrianBankApp)getApplication()).updateAppIconBadge();
                }
            }).attachToRecyclerView(sheetBinding.rvNotifications);
        }
        sheetBinding.btnCloseSheet.setOnClickListener(v -> dialog.dismiss());
        dialog.setOnDismissListener(d -> {
            helper.markAllAsRead();
            checkNotificationBadge();
            ((AntrianBankApp)getApplication()).updateAppIconBadge();
        });
        dialog.show();
    }

    private void showCabangSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        BottomSheetGenericBinding sheetBinding = BottomSheetGenericBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());
        sheetBinding.tvSheetTitle.setText("Lokasi Cabang");
        sheetBinding.tvSheetSubtitle.setText("Menyinkronkan status operasional...");
        sheetBinding.rvSelection.setLayoutManager(new LinearLayoutManager(this));
        ApiConfig.getApiService().getCabang(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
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
                @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            JsonObject data = response.body().getData().getAsJsonObject();
                            JsonElement hariIniEl = data.get("hari_ini");
                            if (hariIniEl != null && !hariIniEl.isJsonNull()) {
                                JsonObject hariIni = hariIniEl.getAsJsonObject();
                                String buka = hariIni.get("jam_buka").getAsString();
                                String tutup = hariIni.get("jam_tutup").getAsString();
                                String bukaFormat = buka.length() >= 5 ? buka.substring(0, 5) : buka;
                                String tutupFormat = tutup.length() >= 5 ? tutup.substring(0, 5) : tutup;
                                c.setHariIni(new Cabang.JamOperasional(bukaFormat, tutupFormat));
                                c.setSedangBuka(checkIsBukaManual(bukaFormat, tutupFormat));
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
                @Override public void onFailure(Call<ApiResponse> call, Throwable t) { if (counter.incrementAndGet() == list.size()) runOnUiThread(() -> { sheetBinding.tvSheetSubtitle.setText("Informasi operasional kantor cabang"); sheetBinding.rvSelection.setAdapter(new InfoCabangAdapter(list)); }); }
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

    private void showHelpSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        LayoutHelpSheetBinding helpBinding = LayoutHelpSheetBinding.inflate(getLayoutInflater());
        dialog.setContentView(helpBinding.getRoot());
        helpBinding.btnCallCenter.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:1500888"));
            startActivity(intent);
        });
        helpBinding.btnCloseHelp.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(AntrianBankApp.ACTION_UPDATE_UI);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(realTimeUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(realTimeUpdateReceiver, filter);
        ambilStatusAntrianAktif();
        checkNotificationBadge();
        if (bannerRunnable != null) handler.postDelayed(bannerRunnable, 4000);
    }

    @Override protected void onPause() {
        super.onPause();
        unregisterReceiver(realTimeUpdateReceiver);
        handler.removeCallbacks(bannerRunnable);
        handler.removeCallbacks(timerRunnable);
        stopPollingStatus();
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

    private class SelectionAdapter extends RecyclerView.Adapter<SelectionAdapter.ViewHolder> {
        private List<?> items; private OnItemSelectedListener listener;
        SelectionAdapter(List<?> items, OnItemSelectedListener listener) { this.items = items; this.listener = listener; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) { return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_selection, p, false)); }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            Object item = items.get(p);
            if (item instanceof NotificationItem) {
                NotificationItem ni = (NotificationItem) item;
                h.title.setText(ni.getTitle()); h.subtitle.setText(ni.getMessage()); h.icon.setImageResource(R.drawable.ic_notification);
            } else { h.title.setText(item.toString()); h.subtitle.setText("Klik untuk bantuan"); h.icon.setImageResource(R.drawable.ic_help); }
            h.icon.setImageTintList(ContextCompat.getColorStateList(HomeActivity.this, R.color.orange_primary));
            h.itemView.setOnClickListener(v -> listener.onSelected(item, p));
        }
        @Override public int getItemCount() { return items.size(); }
        class ViewHolder extends RecyclerView.ViewHolder { TextView title, subtitle; ImageView icon; ViewHolder(View v) { super(v); title = v.findViewById(R.id.itemTitle); subtitle = v.findViewById(R.id.itemSubtitle); icon = v.findViewById(R.id.itemIcon); } }
    }
    interface OnItemSelectedListener { void onSelected(Object item, int pos); }
}
