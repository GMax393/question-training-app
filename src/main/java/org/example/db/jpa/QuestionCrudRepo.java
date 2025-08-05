package org.example.db.jpa;

import org.example.db.entity.OpenQuestionCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface QuestionCrudRepo extends JpaRepository<OpenQuestionCardEntity, Long> {
    Optional<OpenQuestionCardEntity> findByQuestion(String question);
}
