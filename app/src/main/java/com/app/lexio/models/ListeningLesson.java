package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;

public class ListeningLesson {

    @SerializedName("LessonID")
    private int lessonId;

    @SerializedName("LessonTitle")
    private String lessonTitle;

    @SerializedName("LessonDescription")
    private String lessonDescription;   // must exist in JSON or be nullable

    @SerializedName("CourseID")
    private int courseId;               // optional, but useful

    public int getLessonId() {
        return lessonId;
    }

    public String getLessonTitle() {
        return lessonTitle;
    }

    public String getLessonDescription() {
        return lessonDescription;
    }

    public int getCourseId() {
        return courseId;
    }
}
