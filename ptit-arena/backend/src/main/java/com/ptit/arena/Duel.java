package com.ptit.arena;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Entity class Duel {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long problemId; public String player1; public String player2; public String winner;
  public String status = "ONGOING";   // ONGOING | FINISHED
  public Instant createdAt = Instant.now();
}
interface DuelRepo extends JpaRepository<Duel, Long> {}

@Component
class MatchService {
  private static final String WAIT = "mm:waiting", RATING = "rating:elo";
  private final StringRedisTemplate redis; private final DuelRepo duels; private final ProblemRepo probs;
  MatchService(StringRedisTemplate r, DuelRepo d, ProblemRepo p) { redis = r; duels = d; probs = p; }

  int rating(String u) { Double s = redis.opsForZSet().score(RATING, u); return s == null ? 1000 : s.intValue(); }

  /** Ghép cặp: rightPop là thao tác atomic nên 2 người không thể bị ghép trùng. */
  Map<String, Object> join(String user) {
    String existing = redis.opsForValue().get("mm:user:" + user);
    if (existing != null) return Map.of("status", "MATCHED", "duelId", Long.valueOf(existing));
    String other = redis.opsForList().rightPop(WAIT);
    if (other == null || other.equals(user)) { redis.opsForList().leftPush(WAIT, user); return Map.of("status", "WAITING"); }
    List<Problem> ps = probs.findAll();
    if (ps.isEmpty()) throw new IllegalStateException("no problems");
    Duel d = new Duel();
    d.problemId = ps.get(ThreadLocalRandom.current().nextInt(ps.size())).id;
    d.player1 = other; d.player2 = user; duels.save(d);
    for (String u : List.of(other, user))
      redis.opsForValue().set("mm:user:" + u, d.id.toString(), Duration.ofMinutes(15));
    return Map.of("status", "MATCHED", "duelId", d.id);
  }

  boolean canSubmit(Long duelId, String user, Long problemId) {
    return duels.findById(duelId).filter(d -> d.status.equals("ONGOING") && d.problemId.equals(problemId)
        && (user.equals(d.player1) || user.equals(d.player2))).isPresent();
  }

  /** Người AC đầu tiên thắng. setIfAbsent đảm bảo chỉ tính Elo đúng 1 lần dù worker chạy song song. */
  void finish(Long duelId, String winner) {
    Duel d = duels.findById(duelId).orElse(null);
    if (d == null || !(winner.equals(d.player1) || winner.equals(d.player2))) return;
    if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("duel:" + duelId + ":done", "1", Duration.ofDays(1)))) return;
    String loser = winner.equals(d.player1) ? d.player2 : d.player1;
    int[] r = Elo.update(rating(winner), rating(loser));
    redis.opsForZSet().add(RATING, winner, r[0]);
    redis.opsForZSet().add(RATING, loser, r[1]);
    d.winner = winner; d.status = "FINISHED"; duels.save(d);
    redis.delete(List.of("mm:user:" + d.player1, "mm:user:" + d.player2));
  }

  Optional<Duel> get(Long id) { return duels.findById(id); }
  List<Map<String, Object>> top(int n) {
    var out = new ArrayList<Map<String, Object>>(); int rank = 1;
    var set = redis.opsForZSet().reverseRangeWithScores(RATING, 0, n - 1);
    if (set != null) for (var t : set) out.add(Map.of("rank", rank++, "user", t.getValue(), "rating", t.getScore().intValue()));
    return out;
  }
}

@RestController @RequestMapping("/api")
class DuelController {
  record JoinReq(@NotBlank @Size(max = 32) String username) {}
  private final MatchService svc;
  DuelController(MatchService s) { svc = s; }

  @PostMapping("/duel/join") Map<String, Object> join(@Valid @RequestBody JoinReq r) { return svc.join(r.username()); }
  @GetMapping("/duel/status") Map<String, Object> status(@RequestParam String username) { return svc.join(username); }
  @GetMapping("/duel/{id}") ResponseEntity<Map<String, Object>> get(@PathVariable Long id) {
    return svc.get(id).map(d -> ResponseEntity.ok(Map.<String, Object>of("id", d.id, "problemId", d.problemId,
        "player1", d.player1, "player2", d.player2, "status", d.status, "winner", d.winner == null ? "" : d.winner)))
      .orElse(ResponseEntity.notFound().build());
  }
  @GetMapping("/rating/leaderboard") List<Map<String, Object>> top() { return svc.top(20); }
}
