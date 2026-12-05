package com.ptit.arena.repository;

import com.ptit.arena.model.Problem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepo extends JpaRepository<Problem, Long> {
  List<Problem> findBySubject(String subject);
}
