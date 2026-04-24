package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class StatusAntrianData {
    @SerializedName("posisi")
    private int posisi;

    @SerializedName("antrian")
    private Antrian antrian;

    @SerializedName("terlewati")
    private boolean terlewati;

    @SerializedName("selesai")
    private boolean selesai;

    @SerializedName("estimasi_label")
    private String estimasiLabel;

    @SerializedName("jumlah_loket_aktif")
    private int jumlahLoketAktif;

    public int getPosisi() { return posisi; }
    public Antrian getAntrian() { return antrian; }
    public boolean isTerlewati() { return terlewati; }
    public boolean isSelesai() { return selesai; }
    public String getEstimasiLabel() { return estimasiLabel; }
    public int getJumlahLoketAktif() { return jumlahLoketAktif; }
}
