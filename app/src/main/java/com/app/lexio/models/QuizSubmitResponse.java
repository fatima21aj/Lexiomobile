package com.app.lexio.models;

public class QuizSubmitResponse {
    private boolean success;
    private boolean alreadyTaken;
    private int score;
    private int total;
    private String message;

    public boolean isSuccess() { return success; }
    public boolean isAlreadyTaken() { return alreadyTaken; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public String getMessage() { return message; }
}
