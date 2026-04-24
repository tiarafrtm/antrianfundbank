package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RiwayatResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private RiwayatData data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public RiwayatData getData() { return data; }

    public static class RiwayatData {
        @SerializedName("riwayat")
        private List<RiwayatItem> riwayat;

        @SerializedName("pagination")
        private PaginationInfo pagination;

        public List<RiwayatItem> getRiwayat() { return riwayat; }
        public PaginationInfo getPagination() { return pagination; }
    }

    public static class RiwayatItem {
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

        @SerializedName("status_label")
        private String statusLabel;

        @SerializedName("tanggal")
        private String tanggal;

        @SerializedName("jam")
        private String jam;

        @SerializedName("durasi_label")
        private String durasiLabel;

        public String getId() { return id; }
        public int getNomorAntrian() { return nomorAntrian; }
        public String getLayanan() { return layanan; }
        public String getKeperluan() { return keperluan; }
        public String getStatus() { return status; }
        public String getStatusLabel() { return statusLabel; }
        public String getTanggal() { return tanggal; }
        public String getJam() { return jam; }
        public String getDurasiLabel() { return durasiLabel; }
    }

    public static class PaginationInfo {
        @SerializedName("ada_halaman_lagi")
        private boolean adaHalamanLagi;

        public boolean isAdaHalamanLagi() { return adaHalamanLagi; }
    }
}
