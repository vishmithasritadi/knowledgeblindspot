package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.Attempt;
public interface AttemptRepository extends JpaRepository<Attempt, Long> {
	List<Attempt> findByLearnerIdAndStatusOrderByStartedAtDesc(Long learnerId, String status);
	List<Attempt> findByLearnerIdOrderByStartedAtDesc(Long learnerId);
}
