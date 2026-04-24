package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class AntrianItem {
    @SerializedName("id")
    private String id;

    @SerializedName("nomor_antrian")
    private int nomorAntrian;

    @SerializedName("layanan")
    private String layanan;

    @SerializedName("keperluan")
    private String keperluan;

    @SerializedName("status")
    private String status;

    @SerializedName("created_at") // Tambahkan ini untuk menghitung waktu tunggu
    private String createdAt;

    // Getter
    public String getId() { return id; }
    public int getNomorAntrian() { return nomorAntrian; }
    public String getLayanan() { return layanan; }
    public String getKeperluan() { return keperluan; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
