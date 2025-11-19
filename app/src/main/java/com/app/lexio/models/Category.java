package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Category {
    @SerializedName("categoryId")
    private int categoryId;

    @SerializedName("categoryName")
    private String categoryName;

    @SerializedName("lessons")
    private List<Lesson> lessons;

    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public List<Lesson> getLessons() { return lessons; }
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons;
    }
}
