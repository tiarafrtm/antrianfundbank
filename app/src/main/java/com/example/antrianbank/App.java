package com.example.antrianbank;

import android.app.Application;
import com.onesignal.OneSignal;
import com.onesignal.debug.LogLevel;

public class App extends Application {
    // GANTI dengan OneSignal App ID Anda dari dashboard OneSignal
    private static final String ONESIGNAL_APP_ID = "GANTI_DENGAN_APP_ID_ANDA";

    @Override
    public void onCreate() {
        super.onCreate();

        // Verbose Logging untuk debug (Opsional)
        OneSignal.getDebug().setLogLevel(LogLevel.VERBOSE);

        // Inisialisasi OneSignal
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);

        // Minta izin notifikasi (Android 13+)
        OneSignal.getNotifications().requestPermission(true, null);
    }
}
