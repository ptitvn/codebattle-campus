package com.ptit.arena.repository;

import com.ptit.arena.model.ProblemTestCase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemTestCaseRepo extends JpaRepository<ProblemTestCase, Long> {
  List<ProblemTestCase> findByProblemIdOrderByIdAsc(Long problemId);
}
