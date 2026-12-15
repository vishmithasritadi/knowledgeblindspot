package com.knowledgeblindspot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.knowledgeblindspot.entity.Concept;

public interface ConceptRepository extends JpaRepository<Concept, Long> {
	List<Concept> findBySubjectIdAndActiveTrueOrderByNameAsc(Long subjectId);
}
