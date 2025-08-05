package org.example.db.jpa;

import org.example.db.entity.OpenQuestionCardEntity;
import org.example.domain.model.OpenQuestionCard;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuestionEntityMapperImpl implements QuestionEntityMapper {

    @Override
    public OpenQuestionCardEntity mapToEntity(OpenQuestionCard entity) {
        if (entity == null) return null;

        OpenQuestionCardEntity dbEntity = new OpenQuestionCardEntity();
        dbEntity.setQuestion(entity.getQuestion());
        dbEntity.setExpectedAnswer(entity.getExpectedAnswer());
        return dbEntity;
    }

    @Override
    public List<OpenQuestionCardEntity> mapToEntities(List<OpenQuestionCard> entities) {
        if (entities == null) return null;

        return entities.stream()
                .map(this::mapToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public OpenQuestionCard mapFromEntity(OpenQuestionCardEntity entity) {
        if (entity == null) return null;

        return new OpenQuestionCard(entity.getQuestion(), entity.getExpectedAnswer());
    }

    @Override
    public List<OpenQuestionCard> mapFromEntities(List<OpenQuestionCardEntity> entities) {
        if (entities == null) return null;

        return entities.stream()
                .map(this::mapFromEntity)
                .collect(Collectors.toList());
    }
}