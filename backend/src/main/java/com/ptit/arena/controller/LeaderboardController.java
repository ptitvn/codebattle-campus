package com.ptit.arena.controller;

import com.ptit.arena.service.LeaderboardService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {
  private final LeaderboardService board;

  public LeaderboardController(LeaderboardService board) {
    this.board = board;
  }

  @GetMapping
  public List<Map<String, Object>> leaderboard(
      @RequestParam(required = false) String subject,
      @RequestParam(required = false) String classTag) {
    return board.top(20, subject, classTag);
  }
}
