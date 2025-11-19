package com.app.lexio.models;

import java.util.List;

public class QuizFetchResponse {
    private boolean success;
    private String message;
    private List<QuizQuestion> questions;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public List<QuizQuestion> getQuestions() { return questions; }
}
