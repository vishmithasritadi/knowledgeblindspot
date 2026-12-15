package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.AssessmentQuestion;
public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, AssessmentQuestion.Key> {
	List<AssessmentQuestion> findByAssessmentIdOrderByPositionAsc(Long assessmentId);
}
