package com.ptit.arena.controller;

import com.ptit.arena.service.MatchService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DuelController {
  public record JoinReq(@NotBlank @Size(max = 32) String username, String subject) {}
  private final MatchService svc;

  public DuelController(MatchService svc) {
    this.svc = svc;
  }

  @PostMapping("/duel/join")
  public Map<String, Object> join(@Valid @RequestBody JoinReq r) {
    return svc.join(r.username(), r.subject());
  }

  @GetMapping("/duel/status")
  public Map<String, Object> status(@RequestParam String username, @RequestParam(defaultValue = "DSA") String subject) {
    return svc.join(username, subject);
  }

  @GetMapping("/duel/{id}")
  public ResponseEntity<Map<String, Object>> get(@PathVariable Long id) {
    return svc.get(id).map(d -> ResponseEntity.ok(Map.<String, Object>of(
        "id", d.id,
        "problemId", d.problemId,
        "subject", d.subject,
        "player1", d.player1,
        "player2", d.player2,
        "status", d.status,
        "winner", d.winner == null ? "" : d.winner
    ))).orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/rating/leaderboard")
  public List<Map<String, Object>> top() {
    return svc.top(20);
  }
}
