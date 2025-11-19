package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;
public class ListeningLessonResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("lesson")
    private ListeningLesson lesson;

    @SerializedName("media")
    private ListeningMedia media;

    @SerializedName("progress")
    private ListeningProgress progress;

    @SerializedName("quiz")
    private ListeningQuizStatus quiz;

    public boolean isSuccess() { return success; }
    public ListeningLesson getLesson() { return lesson; }
    public ListeningMedia getMedia() { return media; }
    public ListeningProgress getProgress() { return progress; }
    public ListeningQuizStatus getQuiz() { return quiz; }
}
