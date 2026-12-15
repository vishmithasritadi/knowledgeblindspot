package com.knowledgeblindspot.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "questions")
public class Question {
	public enum Type { MULTIPLE_CHOICE, SCENARIO }
	public enum Difficulty { EASY, MEDIUM, HARD }

	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "subject_id", nullable = false)
	private Subject subject;
	@Column(nullable = false, columnDefinition = "TEXT")
	private String prompt;
	@Enumerated(EnumType.STRING)
	@Column(name = "question_type", nullable = false)
	private Type questionType;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Difficulty difficulty;
	@Column(columnDefinition = "TEXT")
	private String explanation;
	@Column(nullable = false)
	private boolean active = true;
	@OneToMany(mappedBy = "question")
	private List<QuestionOption> options = new ArrayList<>();

	public Long getId() { return id; }
	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }
	public String getPrompt() { return prompt; }
	public void setPrompt(String prompt) { this.prompt = prompt; }
	public Type getQuestionType() { return questionType; }
	public void setQuestionType(Type questionType) { this.questionType = questionType; }
	public Difficulty getDifficulty() { return difficulty; }
	public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
	public String getExplanation() { return explanation; }
	public boolean isActive() { return active; }
	public List<QuestionOption> getOptions() { return options; }
}
