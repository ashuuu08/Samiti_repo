package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("access_token")
    public String accessToken;

    @SerializedName("refresh_token")
    public String refreshToken;

    @SerializedName("token_type")
    public String tokenType;

    @SerializedName("user")
    public User user;

    public static class User {
        @SerializedName("id")
        public String id;

        @SerializedName("email")
        public String email;
    }
}
