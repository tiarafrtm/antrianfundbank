package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.R;
import com.example.antrianbank.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        session = SessionManager.getInstance(this);

        // LANGSUNG PINDAH (Hanya 1.5 detik delay visual)
        // Kita tidak perlu menunggu API di Splash Screen agar app terasa cepat
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (session.isLogin()) {
                bukaHome();
            } else {
                bukaLogin();
            }
        }, 1500); 
    }

    private void bukaLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void bukaHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
