package com.knowledgeblindspot.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "assessment_questions")
@IdClass(AssessmentQuestion.Key.class)
public class AssessmentQuestion {
	@Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "assessment_id")
	private Assessment assessment;
	@Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "question_id")
	private Question question;
	@Column(nullable = false)
	private int position;

	public Assessment getAssessment() { return assessment; }
	public Question getQuestion() { return question; }
	public int getPosition() { return position; }
	public static class Key implements Serializable {
		private Long assessment;
		private Long question;
		public Key() {}
		public boolean equals(Object object) {
			if (this == object) return true;
			if (!(object instanceof Key key)) return false;
			return java.util.Objects.equals(assessment, key.assessment)
					&& java.util.Objects.equals(question, key.question);
		}
		public int hashCode() {
			return java.util.Objects.hash(assessment, question);
		}
	}
}
