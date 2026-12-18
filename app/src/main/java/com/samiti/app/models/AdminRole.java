package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class AdminRole {
    @SerializedName("user_id")
    public String userId;

    @SerializedName("role")
    public String role;
}
