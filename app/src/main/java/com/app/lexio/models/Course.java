package com.app.lexio.models;

public class Course {
    private int courseId;
    private String courseName;
    private String courseDescription;
    private int color;
    private int iconResId;
    private int progress; // Optional

    public Course(int courseId, String courseName, String courseDescription) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseDescription = courseDescription;
    }

    // Getters and Setters
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseDescription() { return courseDescription; }
    public void setCourseDescription(String courseDescription) { this.courseDescription = courseDescription; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
}