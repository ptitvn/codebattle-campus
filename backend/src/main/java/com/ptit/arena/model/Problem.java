package com.ptit.arena.model;

import jakarta.persistence.*;

@Entity
@Table(name = "problem")
public class Problem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String title;
  public String subject = "DSA";
  public String difficulty = "EASY";

  @Column(columnDefinition = "TEXT")
  public String description;

  @Column(name = "sample_input", length = 1000)
  public String sampleInput;

  @Column(name = "sample_output", length = 1000)
  public String sampleOutput;

  @Column(name = "starter_python", length = 2000)
  public String starterPython;

  @Column(name = "starter_java", length = 2000)
  public String starterJava;
}
