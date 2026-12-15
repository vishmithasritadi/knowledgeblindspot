package com.knowledgeblindspot.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.dto.ConceptResponse;
import com.knowledgeblindspot.dto.SubjectResponse;
import com.knowledgeblindspot.entity.Concept;
import com.knowledgeblindspot.entity.Subject;
import com.knowledgeblindspot.repository.ConceptRepository;
import com.knowledgeblindspot.repository.SubjectRepository;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

	private final SubjectRepository subjectRepository;
	private final ConceptRepository conceptRepository;

	public SubjectController(SubjectRepository subjectRepository, ConceptRepository conceptRepository) {
		this.subjectRepository = subjectRepository;
		this.conceptRepository = conceptRepository;
	}

	@GetMapping
	public List<SubjectResponse> list(@RequestParam(required = false) String search) {
		return subjectRepository.findByActiveTrueOrderByNameAsc().stream()
				.filter(subject -> search == null || subject.getName().toLowerCase()
						.contains(search.toLowerCase().trim()))
				.map(this::toSubject)
				.toList();
	}

	@GetMapping("/{id}")
	public SubjectResponse get(@PathVariable Long id) {
		return subjectRepository.findById(id).map(this::toSubject)
				.orElseThrow(() -> new com.knowledgeblindspot.exception.ApiException(
						org.springframework.http.HttpStatus.NOT_FOUND, "Subject not found"));
	}

	@GetMapping("/{id}/concepts")
	public List<ConceptResponse> concepts(@PathVariable Long id) {
		return conceptRepository.findBySubjectIdAndActiveTrueOrderByNameAsc(id).stream()
				.map(this::toConcept)
				.toList();
	}

	private SubjectResponse toSubject(Subject subject) {
		return new SubjectResponse(subject.getId(), subject.getName(), subject.getDescription(), subject.isActive());
	}

	private ConceptResponse toConcept(Concept concept) {
		return new ConceptResponse(
				concept.getId(),
				concept.getSubject().getId(),
				concept.getName(),
				concept.getDescription(),
				concept.getDifficulty().name(),
				concept.isActive()
		);
	}
}
