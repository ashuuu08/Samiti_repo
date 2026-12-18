package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class Announcement {
    @SerializedName("id")
    public String id;

    @SerializedName("title")
    public String title;

    @SerializedName("body")
    public String body;

    @SerializedName("is_active")
    public boolean isActive = true;

    @SerializedName("created_by")
    public String createdBy;

    @SerializedName("created_at")
    public String createdAt;
}
