package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;

    @SerializedName("nama")
    private String nama;

    @SerializedName("email") // ← ganti dari nik
    private String email;

    @SerializedName("no_hp")
    private String noHp;

    @SerializedName("role")
    private String role;

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public String getNoHp() { return noHp; }
    public String getRole() { return role; }

    public void setId(String id) { this.id = id; }
    public void setNama(String nama) { this.nama = nama; }
    public void setEmail(String email) { this.email = email; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public void setRole(String role) { this.role = role; }
}
