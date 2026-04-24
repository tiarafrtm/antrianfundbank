package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Cabang {
    @SerializedName("id")
    private int id;

    @SerializedName("nama")
    private String nama;

    @SerializedName("alamat")
    private String alamat;

    @SerializedName("kode")
    private String kode;

    @SerializedName("sedang_buka")
    private boolean sedangBuka;

    @SerializedName("hari_ini")
    private JamOperasional hariIni;

    @SerializedName("jadwal")
    private List<JadwalHarian> jadwal;

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getAlamat() { return alamat; }
    public String getKode() { return kode; }
    public boolean isSedangBuka() { return sedangBuka; }
    public void setSedangBuka(boolean sedangBuka) { this.sedangBuka = sedangBuka; }
    public JamOperasional getHariIni() { return hariIni; }
    public void setHariIni(JamOperasional hariIni) { this.hariIni = hariIni; }
    public List<JadwalHarian> getJadwal() { return jadwal; }

    public static class JamOperasional {
        @SerializedName("jam_buka")
        private String jamBuka;
        @SerializedName("jam_tutup")
        private String jamTutup;

        public JamOperasional(String jamBuka, String jamTutup) {
            this.jamBuka = jamBuka;
            this.jamTutup = jamTutup;
        }

        public String getJamBuka() { return jamBuka; }
        public String getJamTutup() { return jamTutup; }
    }

    public static class JadwalHarian {
        @SerializedName("hari")
        private String hari;
        @SerializedName("jam_buka")
        private String jamBuka;
        @SerializedName("jam_tutup")
        private String jamTutup;
        @SerializedName("is_buka")
        private boolean isBuka;

        public String getHari() { return hari; }
        public String getJamBuka() { return jamBuka; }
        public String getJamTutup() { return jamTutup; }
        public boolean isBuka() { return isBuka; }
    }

    @Override
    public String toString() {
        return nama;
    }
}
