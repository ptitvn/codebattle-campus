package com.ptit.arena.controller;

import com.ptit.arena.model.QuizMatch;
import com.ptit.arena.model.QuizQuestion;
import com.ptit.arena.repository.QuizMatchRepo;
import com.ptit.arena.repository.QuizQuestionRepo;
import com.ptit.arena.service.LeaderboardService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {
  public record StartReq(@NotBlank @Size(max = 32) String username, String subject) {}
  public record AnswerReq(@NotNull Long questionId, @NotBlank String option) {}

  private final QuizQuestionRepo questions;
  private final QuizMatchRepo matches;
  private final LeaderboardService board;

  public QuizController(QuizQuestionRepo q, QuizMatchRepo m, LeaderboardService b) {
    questions = q;
    matches = m;
    board = b;
  }

  @PostMapping("/start")
  public ResponseEntity<Map<String, Object>> start(@Valid @RequestBody StartReq req, java.security.Principal principal) {
    String subj = (req.subject() == null || req.subject().isBlank()) ? "ALL" : req.subject();
    List<QuizQuestion> pool = subj.equals("ALL") ? questions.findAll() : questions.findBySubject(subj);
    if (pool.isEmpty()) pool = questions.findAll();
    if (pool.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "No quiz questions available"));

    List<QuizQuestion> shuffled = new ArrayList<>(pool);
    Collections.shuffle(shuffled);
    int limit = Math.min(15, shuffled.size());
    List<QuizQuestion> picked = shuffled.subList(0, limit);

    QuizMatch m = new QuizMatch();
    m.username = principal.getName();
    m.questionIds = picked.stream().map(q -> q.id.toString()).collect(java.util.stream.Collectors.joining(","));
    m.subject = subj;
    m.totalQuestions = limit;
    m.expiresAt = Instant.now().plusSeconds(180);
    matches.save(m);

    List<Map<String, Object>> qs = picked.stream().map(q -> Map.<String, Object>of(
        "id", q.id,
        "subject", q.subject,
        "question", q.question,
        "options", Map.of("A", q.optionA, "B", q.optionB, "C", q.optionC, "D", q.optionD)
    )).toList();

    return ResponseEntity.ok(Map.of(
        "matchId", m.id,
        "subject", subj,
        "durationSeconds", 180,
        "totalQuestions", limit,
        "questions", qs
    ));
  }

  @org.springframework.transaction.annotation.Transactional
  @PostMapping("/{id}/answer")
  public ResponseEntity<Map<String, Object>> answer(@PathVariable Long id, @Valid @RequestBody AnswerReq req, java.security.Principal principal) {
    QuizMatch m = matches.lockById(id).orElse(null);
    QuizQuestion q = questions.findById(req.questionId()).orElse(null);
    if (m == null || q == null || !m.username.equals(principal.getName())) return ResponseEntity.notFound().build();

    if ("FINISHED".equals(m.status) || Instant.now().isAfter(m.expiresAt)) {
      m.status = "FINISHED";
      matches.save(m);
      return ResponseEntity.ok(Map.of(
          "finished", true,
          "score", m.score,
          "answeredCount", m.answeredCount,
          "totalQuestions", m.totalQuestions
      ));
    }

    if (!Arrays.asList(m.questionIds.split(",")).contains(q.id.toString()) || Arrays.asList(m.answeredIds.split(",")).contains(q.id.toString()) || !req.option().matches("[ABCD]")) return ResponseEntity.badRequest().build();
    m.answeredIds += (m.answeredIds.isEmpty()?"":",") + q.id;
    boolean correct = q.correctOption.equalsIgnoreCase(req.option().trim());
    m.answeredCount++;
    if (correct) m.score += 10;

    boolean finished = m.answeredCount >= m.totalQuestions;
    if (finished) {
      m.status = "FINISHED";
      if (m.score > 0) {
        board.addScore(m.username, m.subject, m.score);
      }
    }
    matches.save(m);

    return ResponseEntity.ok(Map.of(
        "correct", correct,
        "correctOption", q.correctOption,
        "score", m.score,
        "answeredCount", m.answeredCount,
        "totalQuestions", m.totalQuestions,
        "finished", finished
    ));
  }

  @org.springframework.transaction.annotation.Transactional
  @GetMapping("/{id}")
  public ResponseEntity<Map<String, Object>> status(@PathVariable Long id, java.security.Principal principal) {
    return matches.lockById(id).filter(m -> m.username.equals(principal.getName())).map(m -> {
      long rem = Math.max(0, Duration.between(Instant.now(), m.expiresAt).getSeconds());
      if (rem == 0 && !"FINISHED".equals(m.status)) {
        m.status = "FINISHED";
        if (m.score > 0) board.addScore(m.username, m.subject, m.score);
        matches.save(m);
      }
      return ResponseEntity.ok(Map.<String, Object>of(
          "id", m.id,
          "username", m.username,
          "subject", m.subject,
          "score", m.score,
          "answeredCount", m.answeredCount,
          "totalQuestions", m.totalQuestions,
          "status", m.status,
          "remainingSeconds", rem
      ));
    }).orElse(ResponseEntity.notFound().build());
  }
}
