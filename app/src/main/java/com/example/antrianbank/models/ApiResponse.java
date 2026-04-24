package com.example.antrianbank.models;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

public class ApiResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private JsonElement data; // Gunakan JsonElement agar bisa Object atau Array

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public JsonElement getData() { return data; }
}
