package com.ptit.arena.repository;

import com.ptit.arena.model.Submission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepo extends JpaRepository<Submission, Long> {
  List<Submission> findTop20ByUsernameOrderByCreatedAtDesc(String username);
}
