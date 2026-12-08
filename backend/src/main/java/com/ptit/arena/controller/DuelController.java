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
  public record RoomJoinReq(@NotBlank @Size(max = 32) String username, @NotBlank String roomCode) {}
  private final MatchService svc;

  public DuelController(MatchService svc) {
    this.svc = svc;
  }

  @PostMapping("/duel/join")
  public Map<String, Object> join(@Valid @RequestBody JoinReq r, java.security.Principal principal) {
    return svc.join(principal.getName(), r.subject());
  }

  @PostMapping("/duel/room/create")
  public Map<String, Object> createRoom(@Valid @RequestBody JoinReq r, java.security.Principal principal) {
    return svc.createRoom(principal.getName(), r.subject());
  }

  @PostMapping("/duel/room/join")
  public ResponseEntity<Map<String, Object>> joinRoom(@Valid @RequestBody RoomJoinReq r, java.security.Principal principal) {
    Map<String, Object> res = svc.joinRoom(principal.getName(), r.roomCode());
    return res.containsKey("error") ? ResponseEntity.badRequest().body(res) : ResponseEntity.ok(res);
  }

  @GetMapping("/duel/status")
  public Map<String, Object> status(@RequestParam String username, @RequestParam(defaultValue = "DSA") String subject, java.security.Principal principal) {
    return svc.join(principal.getName(), subject);
  }

  @GetMapping("/duel/history")
  public List<Map<String, Object>> history(@RequestParam String username, java.security.Principal principal) {
    return svc.history(principal.getName()).stream().map(d -> Map.<String, Object>of(
        "id", d.id,
        "subject", d.subject,
        "problemId", d.problemId,
        "player1", d.player1,
        "player2", d.player2,
        "winner", d.winner == null ? "" : d.winner,
        "status", d.status,
        "createdAt", d.createdAt.toString()
    )).toList();
  }

  @GetMapping("/duel/{id}")
  public ResponseEntity<Map<String, Object>> get(@PathVariable Long id, java.security.Principal principal) {
    return svc.get(id).filter(d -> principal.getName().equals(d.player1) || principal.getName().equals(d.player2)).map(d -> ResponseEntity.ok(Map.<String, Object>of(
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
