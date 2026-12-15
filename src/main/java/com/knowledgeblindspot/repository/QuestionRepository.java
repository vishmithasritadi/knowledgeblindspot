package com.knowledgeblindspot.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.Question;
public interface QuestionRepository extends JpaRepository<Question, Long> {
	List<Question> findBySubjectIdAndActiveTrueOrderByIdAsc(Long subjectId);
}
