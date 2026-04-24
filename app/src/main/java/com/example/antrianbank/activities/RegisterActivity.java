package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.databinding.ActivityRegisterBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.RegisterRequest;
import com.example.antrianbank.network.ApiConfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnDaftar.setOnClickListener(v -> doDaftar());
        binding.tvSudahPunyaAkun.setOnClickListener(v -> finish());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void doDaftar() {
        String nama = binding.etNama.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim(); // ← Ganti dari etNik
        String noHp = binding.etNoHp.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String konfirmPassword = binding.etKonfirmPassword.getText().toString().trim();

        // Validasi
        boolean valid = true;
        
        // Nama
        if (TextUtils.isEmpty(nama)) {
            binding.tilNama.setError("Nama lengkap wajib diisi");
            valid = false;
        } else {
            binding.tilNama.setError(null);
        }

        // Email (Validasi format email)
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email wajib diisi");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Format email tidak valid");
            valid = false;
        } else {
            binding.tilEmail.setError(null);
        }

        // No HP
        if (TextUtils.isEmpty(noHp)) {
            binding.tilNoHp.setError("Nomor HP wajib diisi");
            valid = false;
        } else {
            binding.tilNoHp.setError(null);
        }

        // Password
        if (password.length() < 6) {
            binding.tilPassword.setError("Kata sandi minimal 6 karakter");
            valid = false;
        } else {
            binding.tilPassword.setError(null);
        }

        // Konfirmasi Password
        if (!password.equals(konfirmPassword)) {
            binding.tilKonfirmPassword.setError("Kata sandi tidak cocok");
            valid = false;
        } else {
            binding.tilKonfirmPassword.setError(null);
        }

        if (!valid) return;

        setLoading(true);

        // Panggil API dengan RegisterRequest yang baru (menggunakan email)
        ApiConfig.getApiService().daftar(new RegisterRequest(nama, email, noHp, password))
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse body = response.body();
                            if (body.isSuccess()) {
                                Toast.makeText(RegisterActivity.this,
                                        "Pendaftaran berhasil! Silakan masuk.", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                finish();
                            } else {
                                Toast.makeText(RegisterActivity.this,
                                        body.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        } else {
                            if (response.code() == 400) {
                                try {
                                    String errMsg = response.errorBody() != null ?
                                            response.errorBody().string() : "Pendaftaran gagal";
                                    if (errMsg.contains("Email sudah terdaftar")) {
                                        binding.tilEmail.setError("Email sudah terdaftar, silakan masuk");
                                    } else {
                                        Toast.makeText(RegisterActivity.this, "Periksa kembali data Anda", Toast.LENGTH_LONG).show();
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(RegisterActivity.this, "Gagal memproses pendaftaran", Toast.LENGTH_LONG).show();
                                }
                            } else {
                                Toast.makeText(RegisterActivity.this,
                                        "Terjadi kesalahan, silakan coba lagi", Toast.LENGTH_LONG).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this,
                                "Periksa koneksi internet Anda", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.btnDaftar.setEnabled(!loading);
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnDaftar.setText(loading ? "" : "Daftar Sekarang");
    }
}
