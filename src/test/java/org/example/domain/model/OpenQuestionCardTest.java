package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Тесты модели OpenQuestionCard")
class OpenQuestionCardTest {

    @Test
    @DisplayName("Должен создать OpenQuestionCard с конструктором по умолчанию")
    void shouldCreateWithDefaultConstructor() {
        OpenQuestionCard card = new OpenQuestionCard();

        assertThat(card).isNotNull();
        assertThat(card.getQuestion()).isNull();
        assertThat(card.getExpectedAnswer()).isNull();
    }

    @Test
    @DisplayName("Должен создать OpenQuestionCard с параметризированным конструктором")
    void shouldCreateWithParameterizedConstructor() {
        String question = "Сколько будет 2+2?";
        String expectedAnswer = "4";

        OpenQuestionCard card = new OpenQuestionCard(question, expectedAnswer);

        assertThat(card).isNotNull();
        assertThat(card.getQuestion()).isEqualTo(question);
        assertThat(card.getExpectedAnswer()).isEqualTo(expectedAnswer);
    }

    @Test
    @DisplayName("Должен корректно устанавливать и возвращать вопрос")
    void shouldSetAndGetQuestion() {
        OpenQuestionCard card = new OpenQuestionCard();
        String question = "Столица Франции?";

        card.setQuestion(question);

        assertThat(card.getQuestion()).isEqualTo(question);
    }

    @Test
    @DisplayName("Должен корректно устанавливать и возвращать ожидаемый ответ")
    void shouldSetAndGetExpectedAnswer() {
        OpenQuestionCard card = new OpenQuestionCard();
        String expectedAnswer = "Париж";

        card.setExpectedAnswer(expectedAnswer);

        assertThat(card.getExpectedAnswer()).isEqualTo(expectedAnswer);
    }

    @Test
    @DisplayName("Должен вернуть true, если ответ совпадает точно")
    void shouldReturnTrueWhenAnswerMatchesExactly() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = card.checkAnswer("4");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен вернуть true, если ответ совпадает без учета регистра")
    void shouldReturnTrueWhenAnswerMatchesCaseInsensitive() {
        OpenQuestionCard card = new OpenQuestionCard("Столица Франции?", "Париж");

        boolean result = card.checkAnswer("ПАРИЖ");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен вернуть true, если ответ совпадает с пробелами по краям")
    void shouldReturnTrueWhenAnswerMatchesWithTrimmedWhitespace() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = card.checkAnswer("  4  ");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен вернуть false, если ответ не совпадает")
    void shouldReturnFalseWhenAnswerDoesNotMatch() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = card.checkAnswer("5");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен вернуть false, если ответ null")
    void shouldReturnFalseWhenAnswerIsNull() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = card.checkAnswer(null);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен вернуть false, если ожидаемый ответ null")
    void shouldReturnFalseWhenExpectedAnswerIsNull() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", null);

        boolean result = card.checkAnswer("4");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен возвращать корректное строковое представление")
    void shouldReturnCorrectStringRepresentation() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        String result = card.toString();

        assertThat(result).contains("Вопрос: Сколько будет 2+2?");
        assertThat(result).contains("Ожидаемый ответ: 4");
    }

    @Test
    @DisplayName("Должен корректно обрабатывать пустую строку ответа")
    void shouldHandleEmptyStringAnswer() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = card.checkAnswer("");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен корректно обрабатывать пустую строку ожидаемого ответа")
    void shouldHandleEmptyStringExpectedAnswer() {
        OpenQuestionCard card = new OpenQuestionCard("Сколько будет 2+2?", "");

        boolean result = card.checkAnswer("4");

        assertThat(result).isFalse();
    }
} 