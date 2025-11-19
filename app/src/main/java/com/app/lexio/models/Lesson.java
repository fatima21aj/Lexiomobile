package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;

public class Lesson {
    @SerializedName("lessonId")
    private int lessonId;

    @SerializedName("lessonTitle")
    private String lessonTitle;

    @SerializedName("lessonDescription")
    private String lessonDescription;

    @SerializedName("lessonUrl")
    private String lessonUrl;

    public int getLessonId() { return lessonId; }
    public String getLessonTitle() { return lessonTitle; }
    public String getLessonDescription() { return lessonDescription; }
    public String getLessonUrl() { return lessonUrl; }
}
