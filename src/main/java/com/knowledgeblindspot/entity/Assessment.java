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
@Table(name = "assessments")
public class Assessment {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "subject_id", nullable = false)
	private Subject subject;
	@Column(nullable = false, length = 160)
	private String title;
	@Column(columnDefinition = "TEXT")
	private String instructions;
	@Column(nullable = false, length = 16)
	private String status = "ACTIVE";
	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	public Long getId() { return id; }
	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getInstructions() { return instructions; }
	public void setInstructions(String instructions) { this.instructions = instructions; }
	public String getStatus() { return status; }
}
