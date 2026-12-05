package com.ptit.arena.model;

import jakarta.persistence.*;

@Entity
@Table(name = "problem_test_case")
public class ProblemTestCase {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(name = "problem_id", nullable = false)
  public Long problemId;

  @Column(name = "input_data", columnDefinition = "TEXT", nullable = false)
  public String inputData;

  @Column(name = "expected_output", columnDefinition = "TEXT", nullable = false)
  public String expectedOutput;

  @Column(name = "is_sample", nullable = false)
  public boolean isSample = false;
}
