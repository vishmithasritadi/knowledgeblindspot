package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.Assessment;
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
	List<Assessment> findBySubjectIdAndStatusOrderByCreatedAtDesc(Long subjectId, String status);
}
