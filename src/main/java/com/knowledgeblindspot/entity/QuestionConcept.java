package com.knowledgeblindspot.entity;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "question_concepts")
@IdClass(QuestionConcept.Key.class)
public class QuestionConcept {
	@Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "question_id")
	private Question question;
	@Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "concept_id")
	private Concept concept;

	public Question getQuestion() { return question; }
	public Concept getConcept() { return concept; }
	public static class Key implements Serializable {
		private Long question;
		private Long concept;
		public Key() {}
		public boolean equals(Object object) {
			if (this == object) return true;
			if (!(object instanceof Key key)) return false;
			return java.util.Objects.equals(question, key.question)
					&& java.util.Objects.equals(concept, key.concept);
		}
		public int hashCode() {
			return java.util.Objects.hash(question, concept);
		}
	}
}
