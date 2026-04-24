package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class Antrian {
    @SerializedName("id")
    private String id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("nomor_antrian")
    private int nomorAntrian;

    @SerializedName("layanan")
    private String layanan;

    @SerializedName("keperluan")
    private String keperluan;

    @SerializedName("status")
    private String status;

    @SerializedName("notif_sent")
    private boolean notifSent;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("called_at")
    private String calledAt;

    @SerializedName("finished_at")
    private String finishedAt;

    // Tambahan Opsional: Nomor Loket
    @SerializedName("loket_number")
    private String loketNumber;

    // Getters
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public int getNomorAntrian() { return nomorAntrian; }
    public String getLayanan() { return layanan; }
    public String getKeperluan() { return keperluan; }
    public String getStatus() { return status; }
    public boolean isNotifSent() { return notifSent; }
    public String getCreatedAt() { return createdAt; }
    public String getCalledAt() { return calledAt; }
    public String getFinishedAt() { return finishedAt; }
    public String getLoketNumber() { return loketNumber; }

    // Helpers status
    public boolean isMenunggu() { return "menunggu".equals(status); }
    public boolean isDipanggil() { return "dipanggil".equals(status); }
    public boolean isSelesai() { return "selesai".equals(status); }
    public boolean isBatal() { return "batal".equals(status); }
}
