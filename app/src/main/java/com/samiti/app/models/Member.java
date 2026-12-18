package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Member implements Serializable {
    @SerializedName("id")
    public String id;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("membership_number")
    public String membershipNumber;

    @SerializedName("verification_token")
    public String verificationToken;

    @SerializedName("full_name")
    public String fullName;

    @SerializedName("guardian_name")
    public String guardianName;

    @SerializedName("mobile_number")
    public String mobileNumber;

    @SerializedName("date_of_birth")
    public String dateOfBirth;

    @SerializedName("gender")
    public String gender;

    @SerializedName("village")
    public String village;

    @SerializedName("district")
    public String district;

    @SerializedName("state")
    public String state;

    @SerializedName("full_address")
    public String fullAddress;

    @SerializedName("photo_url")
    public String photoUrl;

    @SerializedName("joining_date")
    public String joiningDate;

    @SerializedName("status")
    public String status;

    @SerializedName("rejection_reason")
    public String rejectionReason;

    @SerializedName("approved_at")
    public String approvedAt;

    @SerializedName("created_at")
    public String createdAt;
}
