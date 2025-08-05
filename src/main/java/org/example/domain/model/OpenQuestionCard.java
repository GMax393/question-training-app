package org.example.domain.model;

public class OpenQuestionCard {
    private String question;
    private String expectedAnswer;

    public OpenQuestionCard() {}

    public OpenQuestionCard(String question, String expectedAnswer) {
        this.question = question;
        this.expectedAnswer = expectedAnswer;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
    }

    public void setExpectedAnswer(String expectedAnswer) {
        this.expectedAnswer = expectedAnswer;
    }

    public boolean checkAnswer(String answer) {
        if (expectedAnswer == null || answer == null) {
            return false;
        }
        return expectedAnswer.equalsIgnoreCase(answer.trim());
    }

    @Override
    public String toString() {
        return "Вопрос: " + question + "\nОжидаемый ответ: " + expectedAnswer;
    }
}