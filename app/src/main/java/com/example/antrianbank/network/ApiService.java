package com.example.antrianbank.network;

import com.example.antrianbank.models.AmbilAntrianRequest;
import com.example.antrianbank.models.ApiResponse;
import com.example.antrianbank.models.LoginRequest;
import com.example.antrianbank.models.PlayerIdRequest;
import com.example.antrianbank.models.RegisterRequest;
import com.example.antrianbank.models.RiwayatResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ─── AUTH ────────────────────────────────────────────────────
    
    @POST("api/mobile/daftar")
    Call<ApiResponse> daftar(@Body RegisterRequest body);

    @POST("api/mobile/masuk")
    Call<ApiResponse> masuk(@Body LoginRequest body);

    // ✅ SESUAIKAN ENDPOINT (Kemungkinan besar ini path aslinya di sistem lama)
    @POST("api/mobile/update-player-id")
    Call<ApiResponse> updatePlayerid(
            @Header("Authorization") String token,
            @Body PlayerIdRequest body
    );

    // ─── CABANG & JADWAL ──────────────────────────────────────────
    
    @GET("api/mobile/cabang")
    Call<ApiResponse> getCabang(@Header("Authorization") String token);

    @GET("api/mobile/jadwal")
    Call<ApiResponse> getJadwalOperasional(@Query("cabang_id") int cabangId);

    // ─── ANTRIAN ─────────────────────────────────────────────────

    @POST("api/mobile/antrian/ambil")
    Call<ApiResponse> ambilAntrian(
            @Header("Authorization") String token,
            @Body AmbilAntrianRequest body
    );

    @GET("api/mobile/antrian/status")
    Call<ApiResponse> getStatusAntrian(@Header("Authorization") String token);

    @DELETE("api/mobile/antrian/{id}")
    Call<ApiResponse> batalAntrian(
            @Header("Authorization") String token,
            @Path("id") String id
    );

    @GET("api/mobile/antrian/riwayat")
    Call<RiwayatResponse> getRiwayat(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("status") String status,
            @Query("hari") int hari
    );
}
