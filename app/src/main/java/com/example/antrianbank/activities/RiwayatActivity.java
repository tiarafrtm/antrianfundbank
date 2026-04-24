package com.example.antrianbank.activities;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.antrianbank.R;
import com.example.antrianbank.adapters.RiwayatAdapter;
import com.example.antrianbank.databinding.ActivityRiwayatBinding;
import com.example.antrianbank.models.RiwayatResponse;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiwayatActivity extends AppCompatActivity {

    private ActivityRiwayatBinding binding;
    private RiwayatAdapter adapter;
    private SessionManager session;
    private String filterStatus = "";
    private int filterHari = 1; // Default: Hari Ini

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRiwayatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = SessionManager.getInstance(this);
        setupRecyclerView();
        setupListeners();
        
        // Inisialisasi awal tampilan chip
        resetTimeChips();
        setActiveChip(binding.chipHariIni);
        
        muatRiwayat(true);
    }

    private void setupRecyclerView() {
        adapter = new RiwayatAdapter();
        binding.rvRiwayat.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRiwayat.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.swipeRefresh.setOnRefreshListener(() -> muatRiwayat(true));

        binding.chipSemua.setOnClickListener(v -> handleStatusFilter(binding.chipSemua, ""));
        binding.chipSelesai.setOnClickListener(v -> handleStatusFilter(binding.chipSelesai, "selesai"));
        binding.chipBatal.setOnClickListener(v -> handleStatusFilter(binding.chipBatal, "batal"));

        binding.chipWaktuSemua.setOnClickListener(v -> handleTimeFilter(binding.chipWaktuSemua, 0));
        binding.chipHariIni.setOnClickListener(v -> handleTimeFilter(binding.chipHariIni, 1)); 
        binding.chip7Hari.setOnClickListener(v -> handleTimeFilter(binding.chip7Hari, 7));
    }

    private void handleStatusFilter(MaterialButton chip, String status) {
        if (filterStatus.equals(status)) return;
        resetStatusChips();
        setActiveChip(chip);
        filterStatus = status;
        muatRiwayat(true);
    }

    private void handleTimeFilter(MaterialButton chip, int hari) {
        if (filterHari == hari) return;
        resetTimeChips();
        setActiveChip(chip);
        filterHari = hari;
        muatRiwayat(true);
    }

    private void setActiveChip(MaterialButton chip) {
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.orange_primary)));
        chip.setTextColor(Color.WHITE);
        chip.setStrokeWidth(0);
    }

    private void resetStatusChips() {
        MaterialButton[] chips = {binding.chipSemua, binding.chipSelesai, binding.chipBatal};
        for (MaterialButton chip : chips) resetChipStyle(chip);
    }

    private void resetTimeChips() {
        MaterialButton[] chips = {binding.chipWaktuSemua, binding.chipHariIni, binding.chip7Hari};
        for (MaterialButton chip : chips) resetChipStyle(chip);
    }

    private void resetChipStyle(MaterialButton chip) {
        chip.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        chip.setTextColor(Color.parseColor("#374151"));
        chip.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#E5E7EB")));
        chip.setStrokeWidth(1);
    }

    private void muatRiwayat(boolean refresh) {
        if (refresh) {
            adapter.clearData();
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.tvKosong.setVisibility(View.GONE);
        }

        ApiConfig.getApiService().getRiwayat(session.getBearerToken(), 1, 100, filterStatus, filterHari)
                .enqueue(new Callback<RiwayatResponse>() {
                    @Override
                    public void onResponse(Call<RiwayatResponse> call, Response<RiwayatResponse> response) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.swipeRefresh.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            RiwayatResponse.RiwayatData data = response.body().getData();
                            if (data != null && data.getRiwayat() != null) {
                                List<RiwayatResponse.RiwayatItem> listRaw = data.getRiwayat();
                                
                                List<RiwayatResponse.RiwayatItem> filteredList;
                                if (filterHari == 1) {
                                    // Saring HANYA Hari Ini
                                    filteredList = saringBerdasarkanRentangHari(listRaw, 0);
                                } else if (filterHari == 7) {
                                    // Saring 7 Hari Terakhir
                                    filteredList = saringBerdasarkanRentangHari(listRaw, 7);
                                } else {
                                    // Semua Waktu
                                    filteredList = listRaw;
                                }
                                
                                adapter.tambahData(filteredList);
                                binding.tvKosong.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
                            } else {
                                if (refresh) binding.tvKosong.setVisibility(View.VISIBLE);
                            }
                        } else {
                            if (refresh) binding.tvKosong.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<RiwayatResponse> call, Throwable t) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.swipeRefresh.setRefreshing(false);
                        if (refresh) binding.tvKosong.setVisibility(View.VISIBLE);
                    }
                });
    }

    /**
     * Saring data berdasarkan teks tanggal yang tampil agar akurat membedakan hari.
     * @param rentang 0 untuk hari ini saja, 7 untuk seminggu terakhir.
     */
    private List<RiwayatResponse.RiwayatItem> saringBerdasarkanRentangHari(List<RiwayatResponse.RiwayatItem> raw, int rentang) {
        List<RiwayatResponse.RiwayatItem> filtered = new ArrayList<>();
        
        // Pola: "5 Apr 2026" dan "05 Apr 2026"
        SimpleDateFormat sdf1 = new SimpleDateFormat("d MMM yyyy", new Locale("id", "ID"));
        SimpleDateFormat sdf2 = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
        
        List<String> allowedDates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i <= rentang; i++) {
            allowedDates.add(sdf1.format(cal.getTime()));
            allowedDates.add(sdf2.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        for (RiwayatResponse.RiwayatItem item : raw) {
            String itemTgl = item.getTanggal(); // Misal: "Min, 5 Apr 2026"
            if (itemTgl != null) {
                boolean isMatch = false;
                for (String allowed : allowedDates) {
                    if (itemTgl.contains(allowed)) {
                        isMatch = true;
                        break;
                    }
                }
                if (isMatch) filtered.add(item);
            }
        }
        return filtered;
    }
}
