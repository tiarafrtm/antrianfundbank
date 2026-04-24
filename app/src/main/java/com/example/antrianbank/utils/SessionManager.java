package com.example.antrianbank.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SessionManager {

    private static final String PREF_NAME = "bank_prefs";
    private static final String KEY_TOKEN = "bank_token";
    private static final String KEY_USER_ID = "bank_user_id";
    private static final String KEY_USER_NAMA = "bank_user_nama";
    private static final String KEY_USER_EMAIL = "bank_user_email"; // ← ganti dari nik
    private static final String KEY_USER_HP = "bank_user_hp";

    private SharedPreferences prefs;
    private static SessionManager instance;

    private SessionManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    public void simpanSession(String token, String id, String nama, String email, String noHp) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USER_ID, id)
                .putString(KEY_USER_NAMA, nama)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_HP, noHp)
                .apply();
    }

    public void updateProfil(String nama, String email, String noHp) {
        prefs.edit()
                .putString(KEY_USER_NAMA, nama)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_HP, noHp)
                .apply();
    }

    public boolean isLogin() {
        return getToken() != null && !getToken().isEmpty();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getBearerToken() {
        String token = getToken();
        return token != null ? "Bearer " + token : null;
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }

    public String getUserNama() {
        return prefs.getString(KEY_USER_NAMA, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserHp() {
        return prefs.getString(KEY_USER_HP, "");
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
