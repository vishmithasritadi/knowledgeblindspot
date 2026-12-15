package com.knowledgeblindspot.entity;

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
@Table(name = "learner_answers")
public class LearnerAnswer {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "attempt_id", nullable = false)
	private Attempt attempt;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "learner_id", nullable = false)
	private User learner;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "question_id", nullable = false)
	private Question question;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "selected_option_id")
	private QuestionOption selectedOption;
	@Column(nullable = false)
	private boolean correct;
	@Column(nullable = false)
	private int confidence;
	@Column(name = "answered_at", nullable = false)
	private Instant answeredAt = Instant.now();

	public Long getId() { return id; }
	public Attempt getAttempt() { return attempt; }
	public void setAttempt(Attempt attempt) { this.attempt = attempt; }
	public User getLearner() { return learner; }
	public void setLearner(User learner) { this.learner = learner; }
	public Question getQuestion() { return question; }
	public void setQuestion(Question question) { this.question = question; }
	public QuestionOption getSelectedOption() { return selectedOption; }
	public void setSelectedOption(QuestionOption selectedOption) { this.selectedOption = selectedOption; }
	public boolean isCorrect() { return correct; }
	public void setCorrect(boolean correct) { this.correct = correct; }
	public int getConfidence() { return confidence; }
	public void setConfidence(int confidence) { this.confidence = confidence; }
	public Instant getAnsweredAt() { return answeredAt; }
}
