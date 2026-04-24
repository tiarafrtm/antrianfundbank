package com.example.antrianbank;

import android.app.Application;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.example.antrianbank.activities.HomeActivity;
import com.example.antrianbank.models.NotificationItem;
import com.example.antrianbank.models.PlayerIdRequest;
import com.example.antrianbank.network.ApiConfig;
import com.example.antrianbank.utils.NotificationHelper;
import com.example.antrianbank.utils.SessionManager;
import com.onesignal.OneSignal;
import com.onesignal.debug.LogLevel;
import com.onesignal.notifications.INotificationLifecycleListener;
import com.onesignal.notifications.INotificationWillDisplayEvent;

import org.json.JSONObject;

import java.util.UUID;

import me.leolin.shortcutbadger.ShortcutBadger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AntrianBankApp extends Application {

    public static final String ACTION_UPDATE_UI = "com.example.antrianbank.UPDATE_UI";
    private static final String ONESIGNAL_APP_ID = "c4bbe434-09f5-4a40-966e-54fdf0617354";

    @Override
    public void onCreate() {
        super.onCreate();

        OneSignal.getDebug().setLogLevel(LogLevel.VERBOSE);
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);
        
        SessionManager session = SessionManager.getInstance(this);

        if (session.isLogin()) {
            OneSignal.login(session.getUserId());
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                String currentId = OneSignal.getUser().getPushSubscription().getId();
                if (currentId != null && !currentId.isEmpty()) {
                    updatePlayerIdToBackend(session.getBearerToken(), currentId);
                }
            }, 3000);
        }

        // ✅ 1. LISTENER UNTUK SEMUA NOTIF (TAMPILAN)
        OneSignal.getNotifications().addForegroundLifecycleListener(new INotificationLifecycleListener() {
            @Override
            public void onWillDisplay(INotificationWillDisplayEvent event) {
                String title = event.getNotification().getTitle();
                String body = event.getNotification().getBody();
                JSONObject data = event.getNotification().getAdditionalData();

                // Ubah teks jika mengandung kata "dilewati"
                if (body != null && (body.toLowerCase().contains("dilewati") || body.toLowerCase().contains("lewati"))) {
                    body = "Nomor antrean Anda telah dilewati karena tidak hadir saat dipanggil. Silakan ambil antrean kembali.";
                }

                simpanKeRiwayatLokal(title, body, data);
                
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    updateAppIconBadge();
                    sendBroadcast(new Intent(ACTION_UPDATE_UI));
                }, 500);
            }
        });

        // ✅ 2. LISTENER KLIK (KONSISTEN UNTUK SEMUA NOTIF)
        OneSignal.getNotifications().addClickListener(event -> {
            String title = event.getNotification().getTitle();
            String body = event.getNotification().getBody();
            JSONObject data = event.getNotification().getAdditionalData();

            // Simpan ke riwayat jika belum tersimpan (misal dari background)
            if (body != null && (body.toLowerCase().contains("dilewati") || body.toLowerCase().contains("lewati"))) {
                body = "Nomor antrean Anda telah dilewati karena tidak hadir saat dipanggil. Silakan ambil antrean kembali.";
            }
            simpanKeRiwayatLokal(title, body, data);

            // Buka Home dan aktifkan Lonceng
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("OPEN_NOTIF", true);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });

        updateAppIconBadge();
    }

    private void updatePlayerIdToBackend(String token, String playerId) {
        ApiConfig.getApiService().updatePlayerid(token, new PlayerIdRequest(playerId)).enqueue(new Callback<com.example.antrianbank.models.ApiResponse>() {
            @Override public void onResponse(Call<com.example.antrianbank.models.ApiResponse> call, Response<com.example.antrianbank.models.ApiResponse> response) {}
            @Override public void onFailure(Call<com.example.antrianbank.models.ApiResponse> call, Throwable t) {}
        });
    }

    public void updateAppIconBadge() {
        NotificationHelper helper = new NotificationHelper(this);
        ShortcutBadger.applyCount(this, helper.getUnreadCount());
    }

    private void simpanKeRiwayatLokal(String title, String message, JSONObject data) {
        NotificationHelper helper = new NotificationHelper(this);
        helper.addNotification(new NotificationItem(UUID.randomUUID().toString(), title, message, System.currentTimeMillis(), data != null ? data.optString("tipe") : "info"));
    }
}
