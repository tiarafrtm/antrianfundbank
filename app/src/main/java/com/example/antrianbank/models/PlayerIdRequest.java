package com.example.antrianbank.models;

import com.google.gson.annotations.SerializedName;

public class PlayerIdRequest {
    @SerializedName("onesignal_player_id")
    private String playerId;

    public PlayerIdRequest(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
