package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.LearnerAnswer;
public interface LearnerAnswerRepository extends JpaRepository<LearnerAnswer, Long> {
	List<LearnerAnswer> findByAttemptIdOrderByAnsweredAtAsc(Long attemptId);
	List<LearnerAnswer> findByLearnerIdOrderByAnsweredAtDesc(Long learnerId);
	List<LearnerAnswer> findByLearnerIdAndQuestionIdOrderByAnsweredAtDesc(Long learnerId, Long questionId);
}
