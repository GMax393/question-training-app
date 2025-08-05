package org.example.integration;

import org.example.db.dao.QuestionJpaDao;
import org.example.domain.model.OpenQuestionCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DisplayName("QuestionJpaDao Testcontainers Integration Tests")
@EnabledIfSystemProperty(named = "testcontainers.enabled", matches = "true")
class QuestionJpaDaoTestcontainersTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "true");
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @Autowired
    private QuestionJpaDao questionDao;

    @BeforeEach
    void setUp() {
        List<OpenQuestionCard> allQuestions = questionDao.findAll();
        for (OpenQuestionCard question : allQuestions) {
            Optional<OpenQuestionCard> found = questionDao.findByQuestion(question.getQuestion());
            if (found.isPresent()) {
            }
        }
    }

    @Test
    @DisplayName("Should save and retrieve question with PostgreSQL")
    void shouldSaveAndRetrieveQuestionWithPostgreSQL() {
        OpenQuestionCard question = new OpenQuestionCard("What is 2+2?", "4");

        questionDao.add(question);
        List<OpenQuestionCard> allQuestions = questionDao.findAll();

        assertThat(allQuestions).hasSize(1);
        assertThat(allQuestions.get(0).getQuestion()).isEqualTo("What is 2+2?");
        assertThat(allQuestions.get(0).getExpectedAnswer()).isEqualTo("4");
    }

    @Test
    @DisplayName("Should find question by question text with PostgreSQL")
    void shouldFindQuestionByQuestionTextWithPostgreSQL() {
        OpenQuestionCard question = new OpenQuestionCard("What is the capital of France?", "Paris");
        questionDao.add(question);

        Optional<OpenQuestionCard> found = questionDao.findByQuestion("What is the capital of France?");

        assertThat(found).isPresent();
        assertThat(found.get().getQuestion()).isEqualTo("What is the capital of France?");
        assertThat(found.get().getExpectedAnswer()).isEqualTo("Paris");
    }

    @Test
    @DisplayName("Should handle multiple questions with PostgreSQL")
    void shouldHandleMultipleQuestionsWithPostgreSQL() {
        OpenQuestionCard question1 = new OpenQuestionCard("What is 2+2?", "4");
        OpenQuestionCard question2 = new OpenQuestionCard("What is 3+3?", "6");
        OpenQuestionCard question3 = new OpenQuestionCard("What is the capital of France?", "Paris");

        questionDao.add(question1);
        questionDao.add(question2);
        questionDao.add(question3);
        List<OpenQuestionCard> allQuestions = questionDao.findAll();

        assertThat(allQuestions).hasSize(3);
        assertThat(allQuestions).extracting("question")
            .containsExactlyInAnyOrder("What is 2+2?", "What is 3+3?", "What is the capital of France?");
    }

    @Test
    @DisplayName("Should update existing question with PostgreSQL")
    void shouldUpdateExistingQuestionWithPostgreSQL() {
        OpenQuestionCard originalQuestion = new OpenQuestionCard("What is 2+2?", "4");
        questionDao.add(originalQuestion);

        OpenQuestionCard updatedQuestion = new OpenQuestionCard("What is 2+2?", "Four");

        questionDao.update(updatedQuestion);
        Optional<OpenQuestionCard> found = questionDao.findByQuestion("What is 2+2?");

        assertThat(found).isPresent();
        assertThat(found.get().getExpectedAnswer()).isEqualTo("Four");
    }
} 