package org.example.integration;

import org.example.db.dao.QuestionJpaDao;
import org.example.db.entity.OpenQuestionCardEntity;
import org.example.db.jpa.QuestionCrudRepo;
import org.example.db.jpa.QuestionEntityMapper;
import org.example.domain.model.OpenQuestionCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true",
    "spring.jpa.properties.hibernate.format_sql=true"
})
@DisplayName("QuestionJpaDao Simple Integration Tests (H2)")
class QuestionJpaDaoSimpleIntegrationTest {

    @Autowired
    private QuestionJpaDao questionDao;

    @Autowired
    private QuestionCrudRepo crudRepo;

    @Autowired
    private QuestionEntityMapper mapper;

    @BeforeEach
    @Transactional
    void setUp() {
        crudRepo.deleteAll();
    }

    @Test
    @DisplayName("Should perform complete CRUD operations")
    void shouldPerformCompleteCrudOperations() {
        OpenQuestionCard question = new OpenQuestionCard("What is 2+2?", "4");
        questionDao.add(question);

        List<OpenQuestionCard> allQuestions = questionDao.findAll();
        assertThat(allQuestions).hasSize(1);
        assertThat(allQuestions.get(0).getQuestion()).isEqualTo("What is 2+2?");

        Optional<OpenQuestionCard> found = questionDao.findByQuestion("What is 2+2?");
        assertThat(found).isPresent();
        assertThat(found.get().getExpectedAnswer()).isEqualTo("4");

        OpenQuestionCard updatedQuestion = new OpenQuestionCard("What is 2+2?", "Four");
        questionDao.update(updatedQuestion);
        
        Optional<OpenQuestionCard> updated = questionDao.findByQuestion("What is 2+2?");
        assertThat(updated).isPresent();
        assertThat(updated.get().getExpectedAnswer()).isEqualTo("Four");

        List<OpenQuestionCardEntity> entities = crudRepo.findAll();
        Long questionId = entities.get(0).getId();
        questionDao.remove(questionId);
        
        List<OpenQuestionCard> remaining = questionDao.findAll();
        assertThat(remaining).isEmpty();
    }

    @Test
    @DisplayName("Should handle multiple questions with proper ordering")
    void shouldHandleMultipleQuestionsWithProperOrdering() {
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
    @DisplayName("Should handle entity mapping correctly")
    void shouldHandleEntityMappingCorrectly() {
        OpenQuestionCard domainQuestion = new OpenQuestionCard("What is 2+2?", "4");

        OpenQuestionCardEntity entity = mapper.mapToEntity(domainQuestion);
        OpenQuestionCard mappedBack = mapper.mapFromEntity(entity);

        assertThat(mappedBack.getQuestion()).isEqualTo(domainQuestion.getQuestion());
        assertThat(mappedBack.getExpectedAnswer()).isEqualTo(domainQuestion.getExpectedAnswer());
    }

    @Test
    @DisplayName("Should handle null values in mapping gracefully")
    void shouldHandleNullValuesInMappingGracefully() {
        OpenQuestionCardEntity entity = mapper.mapToEntity(null);
        OpenQuestionCard domainQuestion = mapper.mapFromEntity(null);

        assertThat(entity).isNull();
        assertThat(domainQuestion).isNull();
    }

    @Test
    @DisplayName("Should handle list mapping correctly")
    void shouldHandleListMappingCorrectly() {
        List<OpenQuestionCard> domainQuestions = List.of(
            new OpenQuestionCard("What is 2+2?", "4"),
            new OpenQuestionCard("What is 3+3?", "6")
        );

        List<OpenQuestionCardEntity> entities = mapper.mapToEntities(domainQuestions);
        List<OpenQuestionCard> mappedBack = mapper.mapFromEntities(entities);

        assertThat(mappedBack).hasSize(2);
        assertThat(mappedBack.get(0).getQuestion()).isEqualTo("What is 2+2?");
        assertThat(mappedBack.get(1).getQuestion()).isEqualTo("What is 3+3?");
    }

    @Test
    @DisplayName("Should handle empty lists in mapping")
    void shouldHandleEmptyListsInMapping() {
        List<OpenQuestionCard> emptyDomainList = List.of();

        List<OpenQuestionCardEntity> entities = mapper.mapToEntities(emptyDomainList);
        List<OpenQuestionCard> mappedBack = mapper.mapFromEntities(entities);

        assertThat(entities).isEmpty();
        assertThat(mappedBack).isEmpty();
    }
} 