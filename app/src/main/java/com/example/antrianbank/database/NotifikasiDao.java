package com.example.antrianbank.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface NotifikasiDao {
    @Insert
    void insert(NotifikasiEntity notif);

    @Query("SELECT * FROM notifikasi WHERE userId = :userId ORDER BY timestamp DESC")
    List<NotifikasiEntity> getByUser(String userId);

    @Query("SELECT COUNT(*) FROM notifikasi WHERE userId = :userId AND sudahDibaca = 0")
    int countBelumDibaca(String userId);

    @Query("UPDATE notifikasi SET sudahDibaca = 1 WHERE userId = :userId")
    void tandaiSemuaDibaca(String userId);

    @Query("DELETE FROM notifikasi WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM notifikasi WHERE userId = :userId")
    void hapusByUser(String userId);
}
