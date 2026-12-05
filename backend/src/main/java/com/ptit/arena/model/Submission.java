package com.ptit.arena.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "submission")
public class Submission {
  public enum Status { PENDING, RUNNING, ACCEPTED, WRONG_ANSWER, TIME_LIMIT, RUNTIME_ERROR, COMPILE_ERROR }
  public enum Language { PYTHON, JAVA }

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(name = "problem_id", nullable = false)
  public Long problemId;

  @Column(name = "match_id")
  public Long matchId;

  @Column(nullable = false, length = 32)
  public String username;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  public Language language = Language.PYTHON;

  @Column(columnDefinition = "TEXT", nullable = false)
  public String code;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  public Status status = Status.PENDING;

  @Column(name = "passed_cases", nullable = false)
  public int passedCases = 0;

  @Column(name = "total_cases", nullable = false)
  public int totalCases = 0;

  @Column(name = "exec_time_ms", nullable = false)
  public int execTimeMs = 0;

  @Column(length = 500)
  public String message;

  @Column(name = "created_at", nullable = false)
  public Instant createdAt = Instant.now();
}
