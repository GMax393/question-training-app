package org.example.db.jpa;

import org.example.db.entity.OpenQuestionCardEntity;
import org.example.domain.model.OpenQuestionCard;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public interface QuestionEntityMapper {
    OpenQuestionCardEntity mapToEntity(OpenQuestionCard entity);
    List<OpenQuestionCardEntity> mapToEntities(List<OpenQuestionCard> entities);
    OpenQuestionCard mapFromEntity(OpenQuestionCardEntity entity);
    List<OpenQuestionCard> mapFromEntities(List<OpenQuestionCardEntity> entities);
}