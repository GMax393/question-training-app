package org.example.db.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "question_cards")
public class OpenQuestionCardEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "question", nullable = false, length = 1000)
    private String question;
    
    @Column(name = "expected_answer", nullable = false, length = 1000)
    private String expectedAnswer;

    // Конструкторы
    public OpenQuestionCardEntity() {}

    public OpenQuestionCardEntity(String question, String expectedAnswer) {
        this.question = question;
        this.expectedAnswer = expectedAnswer;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}