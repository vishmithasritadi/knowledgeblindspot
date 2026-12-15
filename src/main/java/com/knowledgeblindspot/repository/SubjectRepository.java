package com.knowledgeblindspot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.knowledgeblindspot.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
	List<Subject> findByActiveTrueOrderByNameAsc();
	boolean existsByNameIgnoreCase(String name);
}
