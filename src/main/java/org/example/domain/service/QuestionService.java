package org.example.domain.service;

import org.example.domain.model.OpenQuestionCard;
import org.example.domain.repo.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {
    private final QuestionRepository repository;

    @Autowired
    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    public List<OpenQuestionCard> getAll() {
        return repository.findAll();
    }

    public Optional<OpenQuestionCard> getById(Long id) {
        List<OpenQuestionCard> all = repository.findAll();
        if (id >= 0 && id < all.size()) {
            return Optional.of(all.get(id.intValue()));
        }
        return Optional.empty();
    }

    public boolean contains(OpenQuestionCard task) {
        return repository.findByQuestion(task.getQuestion()).isPresent();
    }

    public void save(OpenQuestionCard task) {
        if (isTaskInvalid(task)) {
            throw new IllegalArgumentException("Некорректные данные вопроса");
        }
        repository.add(task);
    }

    public void delete(Long id) {
        repository.remove(id);
    }

    public boolean isTaskInvalid(OpenQuestionCard task) {
        return task == null ||
                task.getQuestion() == null ||
                task.getQuestion().trim().isEmpty() ||
                task.getExpectedAnswer() == null ||
                task.getExpectedAnswer().trim().isEmpty();
    }

    public boolean checkAnswer(Long questionId, String userAnswer) {
        Optional<OpenQuestionCard> question = getById(questionId);
        return question.map(q -> q.checkAnswer(userAnswer)).orElse(false);
    }
}