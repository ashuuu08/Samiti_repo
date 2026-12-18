package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class GalleryItem {
    @SerializedName("id")
    public String id;

    @SerializedName("title")
    public String title;

    @SerializedName("image_url")
    public String imageUrl;

    @SerializedName("event_date")
    public String eventDate;

    @SerializedName("created_at")
    public String createdAt;
}
