package org.example.db.dao;

import org.example.domain.model.OpenQuestionCard;
import org.example.domain.repo.QuestionRepository;
import java.util.*;

public class QuestionSimpleDao implements QuestionRepository {
    private Map<Long, OpenQuestionCard> questions = new HashMap<>();
    private Long nextId = 1L;

    public QuestionSimpleDao() {
        System.out.println("Используется простое хранилище в памяти");
    }

    @Override
    public List<OpenQuestionCard> findAll() {
        return new ArrayList<>(questions.values());
    }

    @Override
    public Optional<OpenQuestionCard> findByQuestion(String question) {
        return questions.values().stream()
                .filter(q -> q.getQuestion().equals(question))
                .findFirst();
    }

    @Override
    public void add(OpenQuestionCard task) {
        questions.put(nextId++, task);
        System.out.println("Вопрос добавлен (ID: " + (nextId-1) + ")");
    }

    @Override
    public void update(OpenQuestionCard task) {
        questions.entrySet().removeIf(entry ->
                entry.getValue().getQuestion().equals(task.getQuestion()));
        questions.put(nextId++, task);
        System.out.println("Вопрос обновлен");
    }

    @Override
    public void remove(Long id) {
        questions.remove(id);
        System.out.println("Вопрос удален (ID: " + id + ")");
    }
}