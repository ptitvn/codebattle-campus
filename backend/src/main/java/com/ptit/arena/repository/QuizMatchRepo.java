package com.ptit.arena.repository;

import com.ptit.arena.model.QuizMatch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizMatchRepo extends JpaRepository<QuizMatch, Long> {  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select m from QuizMatch m where m.id = :id")
  java.util.Optional<QuizMatch> lockById(@org.springframework.data.repository.query.Param("id") Long id);
}
