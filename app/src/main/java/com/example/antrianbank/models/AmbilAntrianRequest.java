package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class AmbilAntrianRequest {
    @SerializedName("cabang_id")
    private int cabangId;

    @SerializedName("layanan")
    private String layanan;

    @SerializedName("keperluan")
    private String keperluan;

    @SerializedName("onesignal_player_id")
    private String onesignalPlayerId;

    public AmbilAntrianRequest(int cabangId, String layanan, String keperluan, String onesignalPlayerId) {
        this.cabangId = cabangId;
        this.layanan = layanan;
        this.keperluan = keperluan;
        this.onesignalPlayerId = onesignalPlayerId;
    }
}
