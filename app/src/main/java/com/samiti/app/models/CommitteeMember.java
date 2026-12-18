package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class CommitteeMember {
    @SerializedName("id")
    public String id;

    @SerializedName("full_name")
    public String fullName;

    @SerializedName("designation")
    public String designation;

    @SerializedName("mobile_number")
    public String mobileNumber;

    @SerializedName("village")
    public String village;

    @SerializedName("photo_url")
    public String photoUrl;

    @SerializedName("display_order")
    public int displayOrder;
}
