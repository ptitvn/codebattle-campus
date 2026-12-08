package com.ptit.arena.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "arena_user")
public class ArenaUser {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(nullable = false, unique = true, length = 32)
  public String username;

  @Column(name = "class_tag", nullable = false, length = 24)
  public String classTag = "PTIT";

  @Column(name = "guest_token", nullable = false, unique = true, length = 64)
  public String guestToken;

  @Column(name="password_hash") public String passwordHash;
  @Column(nullable=false) public String role = "USER";
  public int elo = 1000;
  public int wins = 0;
  public int losses = 0;

  @Column(name = "created_at", nullable = false)
  public Instant createdAt = Instant.now();
}
