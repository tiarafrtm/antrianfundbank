package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.databinding.ActivityProfilBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.PlayerIdRequest;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.onesignal.OneSignal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfilActivity extends AppCompatActivity {

    private ActivityProfilBinding binding;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfilBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = SessionManager.getInstance(this);

        binding.tvNama.setText(session.getUserNama());
        binding.tvNamaLengkap.setText(session.getUserNama());
        binding.tvEmail.setText(session.getUserEmail());
        binding.tvNoHp.setText(session.getUserHp());
        
        if (!session.getUserNama().isEmpty()) {
            binding.tvInisial.setText(session.getUserNama().substring(0, 1).toUpperCase());
        }

        binding.btnBack.setOnClickListener(v -> finish());
        
        binding.btnKeluar.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Keluar Akun")
                    .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                    .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                        
                        // ✅ 1. HAPUS PLAYER ID DI BACKEND SEBELUM LOGOUT
                        removePlayerIdFromBackend();

                        // 2. SINKRONISASI ONESIGNAL (Logout)
                        OneSignal.logout();
                        
                        // 3. Hapus Session Lokal
                        session.logout();
                        
                        Toast.makeText(ProfilActivity.this, "Berhasil keluar", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void removePlayerIdFromBackend() {
        ApiConfig.getApiService().updatePlayerid(session.getBearerToken(), new PlayerIdRequest(null))
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        Log.d("OneSignal", "Player ID removed from backend");
                    }
                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e("OneSignal", "Failed to remove Player ID", t);
                    }
                });
    }
}
