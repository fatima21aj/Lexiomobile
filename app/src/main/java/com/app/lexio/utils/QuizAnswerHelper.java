package com.app.lexio.utils;

import com.app.lexio.models.QuizQuestion;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.List;

public class QuizAnswerHelper {

    public static String buildAnswersJson(List<QuizQuestion> questions) {
        try {
            JSONArray answersArray = new JSONArray();

            for (QuizQuestion question : questions) {
                if (question.getSelectedOption() != null) {
                    JSONObject answerObj = new JSONObject();
                    answerObj.put("questionId", question.getId()); // FIXED
                    answerObj.put("answer", question.getSelectedOption());
                    answersArray.put(answerObj);
                }
            }

            return answersArray.toString();

        } catch (JSONException e) {
            e.printStackTrace();
            return "[]";
        }
    }

    public static boolean allQuestionsAnswered(List<QuizQuestion> questions) {
        for (QuizQuestion q : questions) {
            if (q.getSelectedOption() == null || q.getSelectedOption().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static int calculateScore(List<QuizQuestion> questions) {
        if (questions == null || questions.isEmpty()) return 0;

        int correct = 0;
        for (QuizQuestion q : questions) {
            if (q.getSelectedOption() != null &&
                    q.getSelectedOption().equalsIgnoreCase(q.getCorrect())) { // FIXED
                correct++;
            }
        }

        return (correct * 100) / questions.size();
    }
}
