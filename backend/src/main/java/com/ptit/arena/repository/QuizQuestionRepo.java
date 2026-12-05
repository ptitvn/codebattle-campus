package com.ptit.arena.repository;

import com.ptit.arena.model.QuizQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizQuestionRepo extends JpaRepository<QuizQuestion, Long> {
  List<QuizQuestion> findBySubject(String subject);
}
