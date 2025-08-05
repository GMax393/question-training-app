package org.example.db.dao;

import org.example.db.entity.OpenQuestionCardEntity;
import org.example.db.jpa.QuestionCrudRepo;
import org.example.db.jpa.QuestionEntityMapper;
import org.example.domain.model.OpenQuestionCard;
import org.example.domain.repo.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class QuestionJpaDao implements QuestionRepository {
    private final QuestionCrudRepo repository;
    private final QuestionEntityMapper mapper;

    @Autowired
    public QuestionJpaDao(QuestionCrudRepo repository, QuestionEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<OpenQuestionCard> findAll() {
        List<OpenQuestionCardEntity> entities = repository.findAll();
        return mapper.mapFromEntities(entities);
    }

    @Override
    public Optional<OpenQuestionCard> findByQuestion(String question) {
        Optional<OpenQuestionCardEntity> entityOpt = repository.findByQuestion(question);
        return entityOpt.map(mapper::mapFromEntity);
    }

    @Override
    public void add(OpenQuestionCard task) {
        OpenQuestionCardEntity entity = mapper.mapToEntity(task);
        repository.save(entity);
    }

    @Override
    public void update(OpenQuestionCard task) {
        Optional<OpenQuestionCardEntity> existingEntityOpt = repository.findByQuestion(task.getQuestion());
        if (existingEntityOpt.isPresent()) {
            OpenQuestionCardEntity existingEntity = existingEntityOpt.get();
            existingEntity.setExpectedAnswer(task.getExpectedAnswer());
            repository.save(existingEntity);
        } else {
            add(task);
        }
    }

    @Override
    public void remove(Long id) {
        repository.deleteById(id);
    }
}