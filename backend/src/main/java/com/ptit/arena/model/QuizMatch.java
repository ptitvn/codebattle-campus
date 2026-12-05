package com.ptit.arena.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "quiz_match")
public class QuizMatch {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String username;
  public String subject;
  public int score = 0;
  @Column(name = "total_questions") public int totalQuestions = 15;
  @Column(name = "answered_count") public int answeredCount = 0;
  public String status = "ONGOING";
  @Column(name = "started_at") public Instant startedAt = Instant.now();
  @Column(name = "expires_at") public Instant expiresAt;
}
