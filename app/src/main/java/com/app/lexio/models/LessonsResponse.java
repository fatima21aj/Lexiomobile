package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;

public class LessonsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private LessonsData data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public LessonsData getData() { return data; }
}