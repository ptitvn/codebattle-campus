package com.ptit.arena.controller;

import com.ptit.arena.model.Problem;
import com.ptit.arena.repository.ProblemRepo;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {
  private final ProblemRepo probs;

  public ProblemController(ProblemRepo probs) {
    this.probs = probs;
  }

  @GetMapping
  public List<Map<String, Object>> problems(@RequestParam(required = false) String subject) {
    List<Problem> list = (subject == null || subject.isBlank() || subject.equalsIgnoreCase("ALL"))
        ? probs.findAll() : probs.findBySubject(subject);
    return list.stream().map(p -> Map.<String, Object>of(
        "id", p.id,
        "title", p.title,
        "subject", p.subject,
        "difficulty", p.difficulty,
        "description", p.description == null ? "" : p.description,
        "sampleInput", p.sampleInput == null ? "" : p.sampleInput,
        "sampleOutput", p.sampleOutput == null ? "" : p.sampleOutput,
        "starterPython", p.starterPython == null ? "" : p.starterPython,
        "starterJava", p.starterJava == null ? "" : p.starterJava
    )).toList();
  }
}
