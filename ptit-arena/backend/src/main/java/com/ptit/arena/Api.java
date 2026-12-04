package com.ptit.arena;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
class Leaderboard {
  private static final String KEY = "leaderboard:global";
  private final StringRedisTemplate redis;
  Leaderboard(StringRedisTemplate r) { redis = r; }
  void addScore(String user, double pts) { redis.opsForZSet().incrementScore(KEY, user, pts); }
  List<Map<String, Object>> top(int n) {
    var res = new ArrayList<Map<String, Object>>(); int rank = 1;
    var set = redis.opsForZSet().reverseRangeWithScores(KEY, 0, n - 1);
    if (set != null) for (var t : set) res.add(Map.of("rank", rank++, "user", t.getValue(), "score", t.getScore()));
    return res;
  }
}

@RestController @RequestMapping("/api")
class ApiController {
  record SubmitReq(@NotNull Long problemId, @NotBlank @Size(max = 32) String username,
                   @NotBlank @Size(max = 20000) String code, Long matchId) {}
  private final SubmissionRepo subs; private final ProblemRepo probs;
  private final SubmissionQueue queue; private final Leaderboard board; private final MatchService match;
  ApiController(SubmissionRepo s, ProblemRepo p, SubmissionQueue q, Leaderboard b, MatchService m) { subs = s; probs = p; queue = q; board = b; match = m; }

  @PostMapping("/submissions")
  ResponseEntity<Map<String, Object>> submit(@Valid @RequestBody SubmitReq req) {
    if (!probs.existsById(req.problemId())) return ResponseEntity.notFound().build();
    if (req.matchId() != null && !match.canSubmit(req.matchId(), req.username(), req.problemId()))
      return ResponseEntity.status(403).build();
    Submission s = new Submission();
    s.matchId = req.matchId();
    s.problemId = req.problemId(); s.username = req.username(); s.code = req.code();
    subs.save(s); queue.push(s.id);
    return ResponseEntity.accepted().body(Map.of("id", s.id, "status", s.status));
  }
  @GetMapping("/submissions/{id}")
  ResponseEntity<Map<String, Object>> get(@PathVariable Long id) {
    return subs.findById(id).map(s -> ResponseEntity.ok(Map.<String, Object>of("id", s.id, "status", s.status)))
        .orElse(ResponseEntity.notFound().build());
  }
  @GetMapping("/problems")
  List<Map<String, Object>> problems() {
    return probs.findAll().stream().map(p -> Map.<String, Object>of("id", p.id, "title", p.title)).toList();
  }
  @GetMapping("/leaderboard") List<Map<String, Object>> leaderboard() { return board.top(20); }

  @Bean CommandLineRunner seed() {
    return a -> { if (probs.count() == 0) {
      String[][] d = {{"A + B","1 2\n","3"},{"Tổng n số","3\n1 2 3\n","6"},{"Số lớn nhất","4\n3 9 2 5\n","9"}};
      for (String[] x : d) { Problem p = new Problem(); p.title = x[0]; p.input = x[1]; p.expected = x[2]; probs.save(p); } } };
  }
}
