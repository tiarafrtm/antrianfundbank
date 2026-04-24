package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName("nama")
    private String nama;

    @SerializedName("email")
    private String email; // ← ganti dari nik

    @SerializedName("no_hp")
    private String noHp;

    @SerializedName("password")
    private String password;

    public RegisterRequest(String nama, String email, String noHp, String password) {
        this.nama = nama;
        this.email = email;
        this.noHp = noHp;
        this.password = password;
    }
}
