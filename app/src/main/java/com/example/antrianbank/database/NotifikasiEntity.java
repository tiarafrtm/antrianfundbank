package com.example.antrianbank.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifikasi")
public class NotifikasiEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String userId;        // Supabase UUID
    public String tipe;          // dipanggil, skip, lewati
    public String judul;
    public String isi;
    public long timestamp;
    public boolean sudahDibaca;

    // Tambahan data spesifik antrean jika ada
    public int nomorAntrian;
    public String layanan;
    public Integer loketNumber;
}
