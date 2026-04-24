package com.example.antrianbank.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.antrianbank.models.NotificationItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class NotificationHelper {
    private static final String PREF_NAME = "antrian_bank_notifications";
    private SharedPreferences prefs;
    private Gson gson;

    public NotificationHelper(Context context) {
        this.gson = new Gson();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public List<NotificationItem> getNotifications() {
        String json = prefs.getString("notifications", null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<NotificationItem>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void addNotification(NotificationItem item) {
        List<NotificationItem> items = getNotifications();
        // Cek duplikasi ID
        for (NotificationItem existing : items) {
            if (existing.getId().equals(item.getId())) return;
        }
        items.add(0, item);
        saveNotifications(items);
    }

    public void deleteNotification(int position) {
        List<NotificationItem> items = getNotifications();
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            saveNotifications(items);
        }
    }

    public void saveNotifications(List<NotificationItem> items) {
        prefs.edit().putString("notifications", gson.toJson(items)).apply();
    }

    public void markAllAsRead() {
        List<NotificationItem> items = getNotifications();
        for (NotificationItem item : items) item.setRead(true);
        saveNotifications(items);
    }

    public int getUnreadCount() {
        int count = 0;
        for (NotificationItem item : getNotifications()) {
            if (!item.isRead()) count++;
        }
        return count;
    }
}
