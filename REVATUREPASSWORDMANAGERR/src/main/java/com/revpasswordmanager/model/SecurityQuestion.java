package com.revpasswordmanager.model;

public class SecurityQuestion {

    private int questionId;
    private int userId;
    private String question;
    private String answer;

    public SecurityQuestion(int userId, String question, String answer) {
        this.userId = userId;
        this.question = question;
        this.answer = answer;
    }

    public int getUserId() {
        return userId;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}
