package com.ptit.arena.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "duel")
public class Duel {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(name = "problem_id", nullable = false)
  public Long problemId;

  @Column(nullable = false, length = 32)
  public String subject = "DSA";

  @Column(nullable = false, length = 32)
  public String player1;

  @Column(nullable = false, length = 32)
  public String player2;

  @Column(length = 32)
  public String winner;

  @Column(nullable = false, length = 20)
  public String status = "ONGOING";

  @Column(name = "created_at", nullable = false)
  public Instant createdAt = Instant.now();

  @Column(name = "finished_at")
  public Instant finishedAt;
}
