package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class VerificationResult {
    @SerializedName("membership_number")
    public String membershipNumber;

    @SerializedName("full_name")
    public String fullName;

    @SerializedName("village")
    public String village;

    @SerializedName("status")
    public String status;

    @SerializedName("photo_url")
    public String photoUrl;

    @SerializedName("joining_date")
    public String joiningDate;
}
