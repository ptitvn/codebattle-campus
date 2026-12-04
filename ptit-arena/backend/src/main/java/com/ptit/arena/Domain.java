package com.ptit.arena;
import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity class Problem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String title;
  @Column(length = 4000) public String input;
  @Column(length = 4000) public String expected;
}
@Entity class Submission {
  public enum Status { PENDING, RUNNING, ACCEPTED, WRONG_ANSWER, TIME_LIMIT, RUNTIME_ERROR }
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long problemId;
  public Long matchId;      // null = luyện tập solo
  public String username;
  @Column(length = 20000) public String code;
  @Enumerated(EnumType.STRING) public Status status = Status.PENDING;
  public Instant createdAt = Instant.now();
}
interface ProblemRepo extends JpaRepository<Problem, Long> {}
interface SubmissionRepo extends JpaRepository<Submission, Long> {}
