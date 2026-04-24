package com.example.antrianbank.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.databinding.ActivitySelesaiBinding;

public class SelesaiActivity extends AppCompatActivity {

    private ActivitySelesaiBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySelesaiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBeranda.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
