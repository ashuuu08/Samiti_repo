package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class Meeting {
    @SerializedName("id")
    public String id;

    @SerializedName("title")
    public String title;

    @SerializedName("agenda")
    public String agenda;

    @SerializedName("meeting_date")
    public String meetingDate;

    @SerializedName("meeting_time")
    public String meetingTime;

    @SerializedName("venue")
    public String venue;

    @SerializedName("status")
    public String status = "SCHEDULED";

    @SerializedName("created_by")
    public String createdBy;

    @SerializedName("created_at")
    public String createdAt;
}
