package com.ptit.arena.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quiz_question")
public class QuizQuestion {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String subject;
  public String question;
  @Column(name = "option_a") public String optionA;
  @Column(name = "option_b") public String optionB;
  @Column(name = "option_c") public String optionC;
  @Column(name = "option_d") public String optionD;
  @Column(name = "correct_option", length = 1) public String correctOption;
}
