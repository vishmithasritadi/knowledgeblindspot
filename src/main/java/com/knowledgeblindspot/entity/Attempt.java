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
@Table(name = "attempts")
public class Attempt {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "learner_id", nullable = false)
	private User learner;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "assessment_id", nullable = false)
	private Assessment assessment;
	@Column(name = "started_at", nullable = false)
	private Instant startedAt = Instant.now();
	@Column(name = "submitted_at")
	private Instant submittedAt;
	private BigDecimal score;
	@Column(name = "correct_count")
	private Integer correctCount;
	@Column(name = "total_count")
	private Integer totalCount;
	@Column(nullable = false)
	private String status = "IN_PROGRESS";

	public Long getId() { return id; }
	public User getLearner() { return learner; }
	public void setLearner(User learner) { this.learner = learner; }
	public Assessment getAssessment() { return assessment; }
	public void setAssessment(Assessment assessment) { this.assessment = assessment; }
	public Instant getStartedAt() { return startedAt; }
	public Instant getSubmittedAt() { return submittedAt; }
	public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
	public BigDecimal getScore() { return score; }
	public void setScore(BigDecimal score) { this.score = score; }
	public Integer getCorrectCount() { return correctCount; }
	public void setCorrectCount(Integer correctCount) { this.correctCount = correctCount; }
	public Integer getTotalCount() { return totalCount; }
	public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
}
