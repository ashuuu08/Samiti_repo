package com.samiti.app.models;

import com.google.gson.annotations.SerializedName;

public class FinanceRecord {
    @SerializedName("id")
    public String id;

    @SerializedName("record_type")
    public String recordType; // CHANDA or KHARCH

    @SerializedName("title")
    public String title;

    @SerializedName("person_name")
    public String personName;

    @SerializedName("amount")
    public double amount;

    @SerializedName("record_date")
    public String recordDate;

    @SerializedName("notes")
    public String notes;
}
