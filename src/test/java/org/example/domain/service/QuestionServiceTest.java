package org.example.domain.service;

import org.example.domain.model.OpenQuestionCard;
import org.example.domain.repo.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("Тесты сервиса QuestionService")
class QuestionServiceTest {

    @Mock
    private QuestionRepository repository;

    private QuestionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new QuestionService(repository);
    }

    @Test
    @DisplayName("Должен вернуть все вопросы, если репозиторий не пустой")
    void shouldReturnAllQuestionsWhenRepositoryHasData() {
        List<OpenQuestionCard> expectedQuestions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4"),
            new OpenQuestionCard("Столица Франции?", "Париж")
        );
        when(repository.findAll()).thenReturn(expectedQuestions);

        List<OpenQuestionCard> result = service.getAll();
        assertThat(result).isEqualTo(expectedQuestions);
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть пустой список, если репозиторий пустой")
    void shouldReturnEmptyListWhenRepositoryIsEmpty() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<OpenQuestionCard> result = service.getAll();

        assertThat(result).isEmpty();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть вопрос по корректному ID")
    void shouldReturnQuestionWhenValidIdIsProvided() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4"),
            new OpenQuestionCard("Столица Франции?", "Париж")
        );
        when(repository.findAll()).thenReturn(questions);

        Optional<OpenQuestionCard> result = service.getById(0L);

        assertThat(result).isPresent();
        assertThat(result.get().getQuestion()).isEqualTo("Сколько будет 2+2?");
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть пусто, если ID вне диапазона")
    void shouldReturnEmptyWhenIdIsOutOfBounds() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4")
        );
        when(repository.findAll()).thenReturn(questions);

        Optional<OpenQuestionCard> result = service.getById(5L);

        assertThat(result).isEmpty();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть пусто, если ID отрицательный")
    void shouldReturnEmptyWhenIdIsNegative() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4")
        );
        when(repository.findAll()).thenReturn(questions);

        Optional<OpenQuestionCard> result = service.getById(-1L);

        assertThat(result).isEmpty();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть true, если вопрос существует")
    void shouldReturnTrueWhenQuestionExists() {
        OpenQuestionCard question = new OpenQuestionCard("Сколько будет 2+2?", "4");
        when(repository.findByQuestion("Сколько будет 2+2?")).thenReturn(Optional.of(question));

        boolean result = service.contains(question);

        assertThat(result).isTrue();
        verify(repository).findByQuestion("Сколько будет 2+2?");
    }

    @Test
    @DisplayName("Должен вернуть false, если вопрос не существует")
    void shouldReturnFalseWhenQuestionDoesNotExist() {
        OpenQuestionCard question = new OpenQuestionCard("Сколько будет 2+2?", "4");
        when(repository.findByQuestion("Сколько будет 2+2?")).thenReturn(Optional.empty());

        boolean result = service.contains(question);

        assertThat(result).isFalse();
        verify(repository).findByQuestion("Сколько будет 2+2?");
    }

    @Test
    @DisplayName("Должен успешно сохранить корректный вопрос")
    void shouldSaveValidQuestionSuccessfully() {
        OpenQuestionCard question = new OpenQuestionCard("Сколько будет 2+2?", "4");

        service.save(question);

        verify(repository).add(question);
    }

    @Test
    @DisplayName("Должен выбросить исключение при сохранении null вопроса")
    void shouldThrowExceptionWhenSavingNullQuestion() {
        assertThatThrownBy(() -> service.save(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Некорректные данные вопроса");
        verify(repository, never()).add(any());
    }

    @Test
    @DisplayName("Должен выбросить исключение при сохранении вопроса с null текстом")
    void shouldThrowExceptionWhenSavingQuestionWithNullQuestionText() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion(null);
        question.setExpectedAnswer("4");

        assertThatThrownBy(() -> service.save(question))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Некорректные данные вопроса");
        verify(repository, never()).add(any());
    }

    @Test
    @DisplayName("Должен выбросить исключение при сохранении вопроса с пустым текстом")
    void shouldThrowExceptionWhenSavingQuestionWithEmptyQuestionText() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("");
        question.setExpectedAnswer("4");

        assertThatThrownBy(() -> service.save(question))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Некорректные данные вопроса");
        verify(repository, never()).add(any());
    }

    @Test
    @DisplayName("Должен выбросить исключение при сохранении вопроса с null ожидаемым ответом")
    void shouldThrowExceptionWhenSavingQuestionWithNullExpectedAnswer() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("Сколько будет 2+2?");
        question.setExpectedAnswer(null);

        assertThatThrownBy(() -> service.save(question))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Некорректные данные вопроса");
        verify(repository, never()).add(any());
    }

    @Test
    @DisplayName("Должен выбросить исключение при сохранении вопроса с пустым ожидаемым ответом")
    void shouldThrowExceptionWhenSavingQuestionWithEmptyExpectedAnswer() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("Сколько будет 2+2?");
        question.setExpectedAnswer("");

        assertThatThrownBy(() -> service.save(question))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Некорректные данные вопроса");
        verify(repository, never()).add(any());
    }

    @Test
    @DisplayName("Должен удалить вопрос по ID")
    void shouldDeleteQuestionById() {
        Long id = 1L;

        service.delete(id);

        verify(repository).remove(id);
    }

    @Test
    @DisplayName("Должен вернуть true, если ответ правильный")
    void shouldReturnTrueWhenAnswerIsCorrect() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4")
        );
        when(repository.findAll()).thenReturn(questions);

        boolean result = service.checkAnswer(0L, "4");

        assertThat(result).isTrue();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть false, если ответ неправильный")
    void shouldReturnFalseWhenAnswerIsIncorrect() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4")
        );
        when(repository.findAll()).thenReturn(questions);

        boolean result = service.checkAnswer(0L, "5");

        assertThat(result).isFalse();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен вернуть false, если вопрос с таким ID не найден")
    void shouldReturnFalseWhenQuestionIdDoesNotExist() {
        List<OpenQuestionCard> questions = Arrays.asList(
            new OpenQuestionCard("Сколько будет 2+2?", "4")
        );
        when(repository.findAll()).thenReturn(questions);

        boolean result = service.checkAnswer(5L, "4");

        assertThat(result).isFalse();
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Должен корректно валидировать null задачу")
    void shouldValidateTaskCorrectlyWhenTaskIsNull() {
        boolean result = service.isTaskInvalid(null);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен корректно валидировать, если вопрос null")
    void shouldValidateTaskCorrectlyWhenQuestionIsNull() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion(null);
        question.setExpectedAnswer("4");

        boolean result = service.isTaskInvalid(question);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен корректно валидировать, если вопрос пустой")
    void shouldValidateTaskCorrectlyWhenQuestionIsEmpty() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("");
        question.setExpectedAnswer("4");

        boolean result = service.isTaskInvalid(question);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен корректно валидировать, если ожидаемый ответ null")
    void shouldValidateTaskCorrectlyWhenExpectedAnswerIsNull() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("Сколько будет 2+2?");
        question.setExpectedAnswer(null);

        boolean result = service.isTaskInvalid(question);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен корректно валидировать, если ожидаемый ответ пустой")
    void shouldValidateTaskCorrectlyWhenExpectedAnswerIsEmpty() {
        OpenQuestionCard question = new OpenQuestionCard();
        question.setQuestion("Сколько будет 2+2?");
        question.setExpectedAnswer("");

        boolean result = service.isTaskInvalid(question);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Должен корректно валидировать корректную задачу")
    void shouldValidateTaskCorrectlyWhenTaskIsValid() {
        OpenQuestionCard question = new OpenQuestionCard("Сколько будет 2+2?", "4");

        boolean result = service.isTaskInvalid(question);

        assertThat(result).isFalse();
    }
} 