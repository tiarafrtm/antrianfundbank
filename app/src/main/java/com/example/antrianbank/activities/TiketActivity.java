package com.example.antrianbank.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.example.antrianbank.AntrianBankApp;
import com.example.antrianbank.databinding.ActivityTiketBinding;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.StatusAntrianData;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.SessionManager;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TiketActivity extends AppCompatActivity {

    private ActivityTiketBinding binding;
    private SessionManager session;
    private String antrianId = "";
    private Handler pollingHandler = new Handler(Looper.getMainLooper());
    private Runnable pollingRunnable;

    // ✅ RECEIVER: Menutup tiket jika ada sinyal update (misal: Selesai/Batal)
    private final BroadcastReceiver realTimeUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (AntrianBankApp.ACTION_UPDATE_UI.equals(intent.getAction())) {
                cekStatusTerbaru();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTiketBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        session = SessionManager.getInstance(this);

        setupWebView();
        ambilIdAntrianAktif();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCetak.setOnClickListener(v -> createWebPrintJob(binding.webView));
    }

    private void setupWebView() {
        WebSettings settings = binding.webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        
        binding.webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                binding.progressLoading.setVisibility(View.VISIBLE);
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                binding.progressLoading.setVisibility(View.GONE);
                binding.btnCetak.setEnabled(true);
                view.loadUrl("javascript:(function() { " +
                        "var hideSelectors = ['header', 'footer', 'nav', 'button', '.no-print', '.navbar', '#header', '#footer'];" +
                        "hideSelectors.forEach(function(s) { " +
                        "   var els = document.querySelectorAll(s); " +
                        "   els.forEach(function(e) { e.style.display='none'; }); " +
                        "}); " +
                        "document.body.style.background = 'white';" +
                        "})()");
            }
        });
    }

    private void cekStatusTerbaru() {
        ApiConfig.getApiService().getStatusAntrian(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        StatusAntrianData data = new Gson().fromJson(response.body().getData(), StatusAntrianData.class);
                        // ✅ Jika sudah selesai, batal, atau terlewati, otomatis tutup halaman tiket
                        if (data == null || data.getAntrian() == null || data.isSelesai() || data.isTerlewati()) {
                            finish();
                        }
                    } catch (Exception e) { finish(); }
                } else { finish(); }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {}
        });
    }

    private void ambilIdAntrianAktif() {
        ApiConfig.getApiService().getStatusAntrian(session.getBearerToken()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        StatusAntrianData data = new Gson().fromJson(response.body().getData(), StatusAntrianData.class);
                        if (data != null && data.getAntrian() != null) {
                            antrianId = data.getAntrian().getId();
                            muatTiketWebView(antrianId);
                            startPollingStatus(); // Mulai cek berkala
                        } else { finish(); }
                    } catch (Exception e) { finish(); }
                }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {}
        });
    }

    private void startPollingStatus() {
        pollingRunnable = new Runnable() {
            @Override public void run() {
                cekStatusTerbaru();
                pollingHandler.postDelayed(this, 7000); // Cek setiap 7 detik
            }
        };
        pollingHandler.postDelayed(pollingRunnable, 7000);
    }

    private void muatTiketWebView(String id) {
        String url = ApiConfig.BASE_URL + "api/mobile/antrian/tiket/" + id;
        Map<String, String> extraHeaders = new HashMap<>();
        extraHeaders.put("Authorization", session.getBearerToken());
        binding.webView.loadUrl(url, extraHeaders);
    }

    private void createWebPrintJob(WebView webView) {
        PrintManager printManager = (PrintManager) this.getSystemService(Context.PRINT_SERVICE);
        String jobName = "Tiket Antrean FundBank";
        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);
        if (printManager != null) {
            printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(AntrianBankApp.ACTION_UPDATE_UI);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(realTimeUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(realTimeUpdateReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(realTimeUpdateReceiver);
        pollingHandler.removeCallbacks(pollingRunnable);
    }
}
