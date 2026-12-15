package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.DiagnosticEvidence;
public interface DiagnosticEvidenceRepository extends JpaRepository<DiagnosticEvidence, Long> {
	List<DiagnosticEvidence> findByLearnerIdOrderByRecordedAtDesc(Long learnerId);
	List<DiagnosticEvidence> findByLearnerIdAndConceptIdOrderByRecordedAtDesc(Long learnerId, Long conceptId);
}
