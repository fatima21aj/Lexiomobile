package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;

public class QuizQuestion {

    @SerializedName("id")
    private int id;

    @SerializedName("text")
    private String text;

    @SerializedName("options")
    private Options options;

    @SerializedName("correct")
    private String correct;
    // Not from API – used only on device
    private String selectedOption;

    public static class Options {
        @SerializedName("A")
        private String A;

        @SerializedName("B")
        private String B;

        @SerializedName("C")
        private String C;

        public String getA() { return A; }
        public String getB() { return B; }
        public String getC() { return C; }
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public String getCorrect() { return correct; }
    public Options getOptions() { return options; }

    public String getSelectedOption() { return selectedOption; }
    public void setSelectedOption(String selectedOption) { this.selectedOption = selectedOption; }
}
