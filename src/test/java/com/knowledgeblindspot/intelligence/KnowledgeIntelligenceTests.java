package com.knowledgeblindspot.intelligence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.knowledgeblindspot.entity.Concept;
import com.knowledgeblindspot.entity.ConceptDependency;
import com.knowledgeblindspot.repository.BlindspotDiagnosisRepository;
import com.knowledgeblindspot.repository.ConceptDependencyRepository;
import com.knowledgeblindspot.repository.DiagnosticEvidenceRepository;
import com.knowledgeblindspot.repository.LearnerAnswerRepository;
import com.knowledgeblindspot.repository.QuestionConceptRepository;
import com.knowledgeblindspot.service.KnowledgeIntelligenceService;

class KnowledgeIntelligenceTests {

	private KnowledgeIntelligenceService service(
			ConceptDependencyRepository dependencyRepository
	) {
		return new KnowledgeIntelligenceService(
				mock(LearnerAnswerRepository.class),
				mock(QuestionConceptRepository.class),
				dependencyRepository,
				mock(DiagnosticEvidenceRepository.class),
				mock(BlindspotDiagnosisRepository.class)
		);
	}

	@Test
	void mismatchRateUsesActualConfidenceAndIncorrectObservations() {
		KnowledgeIntelligenceService service = service(mock(ConceptDependencyRepository.class));
		assertEquals(0.5, service.mismatchCountRate(2, 4), 0.001);
		assertEquals(0.0, service.mismatchCountRate(0, 0), 0.001);
		assertEquals(1.0, service.mismatchCountRate(8, 3), 0.001);
	}

	@Test
	void prerequisiteTraversalIncludesTransitivePrerequisites() {
		ConceptDependencyRepository repository = mock(ConceptDependencyRepository.class);
		Concept variables = mock(Concept.class);
		Concept control = mock(Concept.class);
		Concept collections = mock(Concept.class);
		when(variables.getId()).thenReturn(1L);
		when(control.getId()).thenReturn(2L);
		when(collections.getId()).thenReturn(3L);

		ConceptDependency controlDependency = mock(ConceptDependency.class);
		when(controlDependency.getPrerequisite()).thenReturn(variables);
		ConceptDependency collectionsDependency = mock(ConceptDependency.class);
		when(collectionsDependency.getPrerequisite()).thenReturn(control);

		when(repository.findByConceptId(3L)).thenReturn(List.of(collectionsDependency));
		when(repository.findByConceptId(2L)).thenReturn(List.of(controlDependency));
		when(repository.findByConceptId(1L)).thenReturn(List.of());

		java.util.Set<Concept> prerequisites = service(repository).prerequisitesOf(collections);
		assertTrue(prerequisites.contains(variables));
		assertTrue(prerequisites.contains(control));
		assertEquals(2, prerequisites.size());
	}
}
