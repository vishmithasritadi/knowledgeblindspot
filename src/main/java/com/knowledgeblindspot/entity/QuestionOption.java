package com.knowledgeblindspot.entity;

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
@Table(name = "question_options")
public class QuestionOption {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "question_id", nullable = false)
	private Question question;
	@Column(nullable = false, columnDefinition = "TEXT")
	private String text;
	@Column(nullable = false)
	private boolean correct;

	public Long getId() { return id; }
	public Question getQuestion() { return question; }
	public String getText() { return text; }
	public boolean isCorrect() { return correct; }
	public void setCorrect(boolean correct) { this.correct = correct; }
	public void setQuestion(Question question) { this.question = question; }
	public void setText(String text) { this.text = text; }
}
