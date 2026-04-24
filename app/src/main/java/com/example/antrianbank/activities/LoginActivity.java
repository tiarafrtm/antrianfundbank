package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.databinding.ActivityLoginBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.LoginRequest;
import com.example.antrianbank.models.LoginResponse;
import com.example.antrianbank.models.PlayerIdRequest;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.google.gson.Gson;
import com.onesignal.OneSignal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = SessionManager.getInstance(this);

        if (session.isLogin()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        }

        binding.btnMasuk.setOnClickListener(v -> login());
        binding.tvDaftar.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void login() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan Password harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnMasuk.setEnabled(false);

        LoginRequest loginRequest = new LoginRequest(email, password);
        ApiConfig.getApiService().masuk(loginRequest).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnMasuk.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    try {
                        LoginResponse loginData = new Gson().fromJson(response.body().getData(), LoginResponse.class);
                        String userId = loginData.getUser().getId();
                        String token = loginData.getToken();
                        
                        // 1. Simpan Session Lokal
                        session.simpanSession(
                                token,
                                userId,
                                loginData.getUser().getNama(),
                                loginData.getUser().getEmail(),
                                loginData.getUser().getNoHp()
                        );

                        // 2. SINKRONISASI ONESIGNAL
                        OneSignal.login(userId);
                        OneSignal.getUser().getPushSubscription().optIn();

                        // ✅ 3. KIRIM PLAYER ID KE BACKEND
                        String playerId = OneSignal.getUser().getPushSubscription().getId();
                        if (playerId != null) {
                            updatePlayerIdOnBackend(token, playerId);
                        }

                        Toast.makeText(LoginActivity.this, "Selamat Datang, " + loginData.getUser().getNama(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                    } catch (Exception e) {
                        Log.e("LoginError", "Error parsing", e);
                        Toast.makeText(LoginActivity.this, "Gagal memproses data login", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Email atau Password salah", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnMasuk.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Terjadi kesalahan koneksi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePlayerIdOnBackend(String token, String playerId) {
        ApiConfig.getApiService().updatePlayerid("Bearer " + token, new PlayerIdRequest(playerId))
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        Log.d("OneSignal", "Player ID updated to backend: " + playerId);
                    }
                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e("OneSignal", "Failed to update Player ID", t);
                    }
                });
    }
}
