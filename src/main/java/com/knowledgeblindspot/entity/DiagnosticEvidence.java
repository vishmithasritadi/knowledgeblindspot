package com.knowledgeblindspot.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "diagnostic_evidence")
public class DiagnosticEvidence {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "learner_id", nullable = false)
	private User learner;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "concept_id", nullable = false)
	private Concept concept;
	@Column(name = "evidence_type", nullable = false)
	private String evidenceType;
	@Column(name = "evidence_value", nullable = false)
	private BigDecimal evidenceValue;
	@Column(nullable = false)
	private int observations;
	@Column(name = "evidence_text", nullable = false, columnDefinition = "TEXT")
	private String evidenceText;
	@Column(name = "recorded_at", nullable = false)
	private Instant recordedAt = Instant.now();

	public Long getId() { return id; }
	public void setLearner(User learner) { this.learner = learner; }
	public User getLearner() { return learner; }
	public Concept getConcept() { return concept; }
	public void setConcept(Concept concept) { this.concept = concept; }
	public String getEvidenceType() { return evidenceType; }
	public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }
	public BigDecimal getEvidenceValue() { return evidenceValue; }
	public void setEvidenceValue(BigDecimal evidenceValue) { this.evidenceValue = evidenceValue; }
	public int getObservations() { return observations; }
	public void setObservations(int observations) { this.observations = observations; }
	public String getEvidenceText() { return evidenceText; }
	public void setEvidenceText(String evidenceText) { this.evidenceText = evidenceText; }
}
