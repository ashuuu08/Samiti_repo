package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class CorrectionRequest {
    @SerializedName("id")
    public String id;

    @SerializedName("member_id")
    public String memberId;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("requested_changes")
    public String requestedChanges;

    @SerializedName("status")
    public String status = "PENDING";
}
