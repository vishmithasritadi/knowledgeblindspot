package com.knowledgeblindspot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.knowledgeblindspot.entity.ConceptDependency;

public interface ConceptDependencyRepository extends JpaRepository<ConceptDependency, Long> {
	List<ConceptDependency> findByConceptId(Long conceptId);
	List<ConceptDependency> findByPrerequisiteId(Long prerequisiteId);
}
