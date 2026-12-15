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
@Table(name = "blindspot_diagnoses")
public class BlindspotDiagnosis {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "learner_id", nullable = false)
	private User learner;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "concept_id", nullable = false)
	private Concept concept;
	@Column(nullable = false)
	private BigDecimal score;
	@Column(nullable = false, length = 16)
	private String status;
	@Column(columnDefinition = "TEXT")
	private String limitations;
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();

	public Long getId() { return id; }
	public User getLearner() { return learner; }
	public void setLearner(User learner) { this.learner = learner; }
	public Concept getConcept() { return concept; }
	public void setConcept(Concept concept) { this.concept = concept; }
	public BigDecimal getScore() { return score; }
	public void setScore(BigDecimal score) { this.score = score; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getLimitations() { return limitations; }
	public void setLimitations(String limitations) { this.limitations = limitations; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
