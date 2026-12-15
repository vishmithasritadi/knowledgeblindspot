package com.knowledgeblindspot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "concept_dependencies", uniqueConstraints =
		@UniqueConstraint(columnNames = {"concept_id", "prerequisite_id"}))
public class ConceptDependency {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "concept_id", nullable = false)
	private Concept concept;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "prerequisite_id", nullable = false)
	private Concept prerequisite;

	public Long getId() { return id; }
	public Concept getConcept() { return concept; }
	public void setConcept(Concept concept) { this.concept = concept; }
	public Concept getPrerequisite() { return prerequisite; }
	public void setPrerequisite(Concept prerequisite) { this.prerequisite = prerequisite; }
}
