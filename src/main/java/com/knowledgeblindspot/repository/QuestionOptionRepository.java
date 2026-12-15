package com.knowledgeblindspot.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowledgeblindspot.entity.QuestionOption;
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {}
