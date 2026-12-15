package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.QuestionConcept;
public interface QuestionConceptRepository extends JpaRepository<QuestionConcept, QuestionConcept.Key> {
	List<QuestionConcept> findByQuestionId(Long questionId);
}
