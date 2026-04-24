package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.databinding.ActivityKonfirmasiAntrianBinding;
import com.example.antrianbank.models.AmbilAntrianRequest;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.onesignal.OneSignal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KonfirmasiAntrianActivity extends AppCompatActivity {

    private ActivityKonfirmasiAntrianBinding binding;
    private SessionManager session;
    private String layanan;
    private String keperluan;
    private int cabangId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKonfirmasiAntrianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = SessionManager.getInstance(this);
        
        // Ambil data dari Intent menggunakan konstanta yang sudah kita tambahkan
        layanan = getIntent().getStringExtra(PilihLayananActivity.EXTRA_LAYANAN);
        keperluan = getIntent().getStringExtra("keperluan");
        cabangId = getIntent().getIntExtra("cabang_id", -1);

        if (keperluan == null) keperluan = "Umum";

        setupUI();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnBatal.setOnClickListener(v -> finish());
        binding.btnAmbil.setOnClickListener(v -> ambilAntrian());
    }

    private void setupUI() {
        if (layanan == null) return;
        
        binding.tvNamaLayanan.setText(layanan.equalsIgnoreCase("cs") ? "Customer Service" : "Teller");
        binding.tvNamaNasabah.setText(session.getUserNama());
        binding.tvNikNasabah.setText("Email: " + session.getUserEmail());
        binding.tvHpNasabah.setText("HP: " + session.getUserHp());

        if (layanan.equalsIgnoreCase("teller")) {
            binding.tvDeskripsiLayanan.setText("Layanan setor tunai, tarik tunai, transfer, dan transaksi perbankan lainnya.");
            binding.ivIconLayanan.setImageResource(com.example.antrianbank.R.drawable.ic_teller);
        } else {
            binding.tvDeskripsiLayanan.setText("Layanan pembukaan rekening, kartu ATM, dan informasi produk bank.");
            binding.ivIconLayanan.setImageResource(com.example.antrianbank.R.drawable.ic_cs);
        }
    }

    private void ambilAntrian() {
        setLoading(true);

        String playerId = "";
        try {
            playerId = OneSignal.getUser().getPushSubscription().getId();
            if (playerId == null) playerId = "";
        } catch (Exception e) {
            playerId = "";
        }

        AmbilAntrianRequest request = new AmbilAntrianRequest(
                cabangId, 
                layanan, 
                keperluan, 
                playerId
        );

        ApiConfig.getApiService().ambilAntrian(session.getBearerToken(), request)
                .enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse body = response.body();
                    if (body.isSuccess()) {
                        Toast.makeText(KonfirmasiAntrianActivity.this, "Antrean berhasil diambil!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(KonfirmasiAntrianActivity.this, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(KonfirmasiAntrianActivity.this, body.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(KonfirmasiAntrianActivity.this, "Gagal memproses antrean", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(KonfirmasiAntrianActivity.this, "Periksa koneksi internet Anda", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnAmbil.setEnabled(!loading);
        binding.btnBatal.setEnabled(!loading);
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnAmbil.setText(loading ? "" : "Konfirmasi Antrian");
    }
}
