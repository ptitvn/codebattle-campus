package com.ptit.arena.controller;

import com.ptit.arena.model.Submission;
import com.ptit.arena.queue.SubmissionQueue;
import com.ptit.arena.repository.ProblemRepo;
import com.ptit.arena.repository.SubmissionRepo;
import com.ptit.arena.service.ArenaEvents;
import com.ptit.arena.service.MatchService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
public class SubmissionController {
  public record SubmitReq(@NotNull Long problemId, @NotBlank @Size(max = 32) String username,
                          @NotBlank @Size(max = 20000) String code, String language, Long matchId) {}

  private final SubmissionRepo subs;
  private final ProblemRepo probs;
  private final SubmissionQueue queue;
  private final MatchService match;
  private final ArenaEvents events;

  public SubmissionController(
      SubmissionRepo subs,
      ProblemRepo probs,
      SubmissionQueue queue,
      MatchService match,
      ArenaEvents events) {
    this.subs = subs;
    this.probs = probs;
    this.queue = queue;
    this.match = match;
    this.events = events;
  }

  @PostMapping("/submissions")
  public ResponseEntity<Map<String, Object>> submit(@Valid @RequestBody SubmitReq req, java.security.Principal principal) {
    if (!principal.getName().equals(req.username())) return ResponseEntity.status(403).build();
    if (!probs.existsById(req.problemId())) return ResponseEntity.notFound().build();
    if (req.matchId() != null && !match.canSubmit(req.matchId(), req.username(), req.problemId())) {
      return ResponseEntity.status(403).build();
    }

    Submission.Language lang = Submission.Language.PYTHON;
    if (req.language() != null && req.language().equalsIgnoreCase("JAVA")) {
      lang = Submission.Language.JAVA;
    }

    Submission s = new Submission();
    s.matchId = req.matchId();
    s.problemId = req.problemId();
    s.username = req.username();
    s.language = lang;
    s.code = req.code();
    subs.save(s);
    queue.push(s.id);
    return ResponseEntity.accepted().body(Map.of("id", s.id, "status", s.status, "language", s.language));
  }

  @GetMapping("/submissions/{id}")
  public ResponseEntity<Map<String, Object>> get(@PathVariable Long id, java.security.Principal principal) {
    return subs.findById(id).filter(s -> s.username.equals(principal.getName())).map(s -> ResponseEntity.ok(Map.<String, Object>of(
        "id", s.id,
        "status", s.status,
        "language", s.language,
        "passedCases", s.passedCases,
        "totalCases", s.totalCases,
        "execTimeMs", s.execTimeMs,
        "message", s.message == null ? "" : s.message
    ))).orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/submissions")
  public List<Map<String, Object>> recent(@RequestParam String username, java.security.Principal principal) {
    username = principal.getName();
    return subs.findTop20ByUsernameOrderByCreatedAtDesc(username).stream()
        .map(s -> Map.<String, Object>of(
            "id", s.id,
            "problemId", s.problemId,
            "language", s.language,
            "status", s.status,
            "passedCases", s.passedCases,
            "totalCases", s.totalCases,
            "execTimeMs", s.execTimeMs
        )).toList();
  }

  @GetMapping(value = "/events/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter stream() {
    return events.subscribe();
  }
}
