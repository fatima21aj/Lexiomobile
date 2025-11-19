package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LessonsData {
    @SerializedName("courseId")
    private int courseId;

    @SerializedName("courseName")
    private String courseName;

    @SerializedName("courseDescription")
    private String courseDescription;

    @SerializedName("hasCategories")
    private boolean hasCategories;

    @SerializedName("categories")
    private List<Category> categories;

    @SerializedName("lessons")
    private List<Lesson> lessons;

    @SerializedName("totalLessons")
    private int totalLessons;

    // Getters
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getCourseDescription() { return courseDescription; }
    public boolean isHasCategories() { return hasCategories; }
    public List<Category> getCategories() { return categories; }
    public List<Lesson> getLessons() { return lessons; }
    public int getTotalLessons() { return totalLessons; }
}