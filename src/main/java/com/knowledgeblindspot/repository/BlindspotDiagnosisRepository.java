package com.knowledgeblindspot.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.BlindspotDiagnosis;
public interface BlindspotDiagnosisRepository extends JpaRepository<BlindspotDiagnosis, Long> {
	List<BlindspotDiagnosis> findByLearnerIdOrderByUpdatedAtDesc(Long learnerId);
	Optional<BlindspotDiagnosis> findByLearnerIdAndConceptId(Long learnerId, Long conceptId);
}
