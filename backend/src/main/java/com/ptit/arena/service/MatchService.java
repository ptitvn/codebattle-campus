package com.ptit.arena.service;

import com.ptit.arena.model.ArenaUser;
import com.ptit.arena.model.Duel;
import com.ptit.arena.model.Problem;
import com.ptit.arena.repository.ArenaUserRepo;
import com.ptit.arena.repository.DuelRepo;
import com.ptit.arena.repository.ProblemRepo;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class MatchService {
  private static final String WAIT_PREFIX = "mm:waiting:";
  private static final String RATING = "rating:elo";
  private final StringRedisTemplate redis;
  private final DuelRepo duels;
  private final ProblemRepo probs;
  private final ArenaUserRepo users;
  private final ArenaEvents events;

  public MatchService(StringRedisTemplate r, DuelRepo d, ProblemRepo p, ArenaUserRepo u, ArenaEvents e) {
    redis = r;
    duels = d;
    probs = p;
    users = u;
    events = e;
  }

  public int rating(String u) {
    Double s = redis.opsForZSet().score(RATING, u);
    if (s != null) return s.intValue();
    return users.findByUsername(u).map(x -> x.elo).orElse(1000);
  }

  /** Ghép cặp: rightPop là thao tác atomic nên 2 người không thể bị ghép trùng. */
  public Map<String, Object> join(String user, String subject) {
    String subj = (subject == null || subject.isBlank()) ? "DSA" : subject;
    String existing = redis.opsForValue().get("mm:user:" + user);
    if (existing != null) {
      return Map.of("status", "MATCHED", "duelId", Long.valueOf(existing));
    }
    String waitKey = WAIT_PREFIX + subj;
    String other = redis.opsForList().rightPop(waitKey);
    if (other == null || other.equals(user)) {
      if (other == null) {
        redis.opsForList().leftPush(waitKey, user);
      } else {
        redis.opsForList().leftPush(waitKey, other);
      }
      return Map.of("status", "WAITING", "subject", subj);
    }

    List<Problem> ps = probs.findBySubject(subj);
    if (ps.isEmpty()) ps = probs.findAll();
    if (ps.isEmpty()) throw new IllegalStateException("no problems");

    Duel d = new Duel();
    d.subject = subj;
    d.problemId = ps.get(ThreadLocalRandom.current().nextInt(ps.size())).id;
    d.player1 = other;
    d.player2 = user;
    duels.save(d);

    for (String u : List.of(other, user)) {
      redis.opsForValue().set("mm:user:" + u, d.id.toString(), Duration.ofMinutes(15));
    }
    events.publish("duel", Map.of(
        "duelId", d.id,
        "status", "ONGOING",
        "player1", d.player1,
        "player2", d.player2,
        "problemId", d.problemId
    ));
    return Map.of("status", "MATCHED", "duelId", d.id);
  }

  public Map<String, Object> createRoom(String user, String subject) {
    String subj = (subject == null || subject.isBlank()) ? "DSA" : subject;
    String code = "PTIT-" + (1000 + ThreadLocalRandom.current().nextInt(9000));
    redis.opsForValue().set("room:" + code, user + "|" + subj, Duration.ofMinutes(15));
    return Map.of("roomCode", code, "subject", subj, "status", "WAITING");
  }

  public Map<String, Object> joinRoom(String user, String roomCode) {
    String code = roomCode == null ? "" : roomCode.trim().toUpperCase();
    String val = redis.opsForValue().getAndDelete("room:" + code);
    if (val == null) {
      return Map.of("error", "Phòng không tồn tại hoặc đã hết hạn");
    }
    String[] parts = val.split("\\|");
    String host = parts[0];
    String subj = parts.length > 1 ? parts[1] : "DSA";
    if (host.equals(user)) {
      redis.opsForValue().set("room:" + code, val, Duration.ofMinutes(15));
      return Map.of("status", "WAITING", "roomCode", code);
    }

    List<Problem> ps = probs.findBySubject(subj);
    if (ps.isEmpty()) ps = probs.findAll();
    if (ps.isEmpty()) throw new IllegalStateException("no problems");

    Duel d = new Duel();
    d.subject = subj;
    d.problemId = ps.get(ThreadLocalRandom.current().nextInt(ps.size())).id;
    d.player1 = host;
    d.player2 = user;
    duels.save(d);

    for (String u : List.of(host, user)) {
      redis.opsForValue().set("mm:user:" + u, d.id.toString(), Duration.ofMinutes(15));
    }
    events.publish("duel", Map.of(
        "duelId", d.id,
        "status", "ONGOING",
        "player1", d.player1,
        "player2", d.player2,
        "problemId", d.problemId
    ));
    return Map.of("status", "MATCHED", "duelId", d.id);
  }

  public List<Duel> history(String username) {
    return duels.findTop20ByPlayer1OrPlayer2OrderByCreatedAtDesc(username, username);
  }

  public boolean canSubmit(Long duelId, String user, Long problemId) {
    return duels.findById(duelId)
        .filter(d -> d.status.equals("ONGOING")
            && d.problemId.equals(problemId)
            && (user.equals(d.player1) || user.equals(d.player2)))
        .isPresent();
  }

  /** Người AC đầu tiên thắng. setIfAbsent đảm bảo chỉ tính Elo đúng 1 lần dù worker chạy song song. */
  public void finish(Long duelId, String winner) {
    Duel d = duels.findById(duelId).orElse(null);
    if (d == null || !(winner.equals(d.player1) || winner.equals(d.player2))) return;
    if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("duel:" + duelId + ":done", "1", Duration.ofDays(1)))) {
      return;
    }

    String loser = winner.equals(d.player1) ? d.player2 : d.player1;
    int[] r = Elo.update(rating(winner), rating(loser));
    redis.opsForZSet().add(RATING, winner, r[0]);
    redis.opsForZSet().add(RATING, loser, r[1]);

    users.findByUsername(winner).ifPresent(u -> { u.elo = r[0]; u.wins++; users.save(u); });
    users.findByUsername(loser).ifPresent(u -> { u.elo = r[1]; u.losses++; users.save(u); });

    d.winner = winner;
    d.status = "FINISHED";
    d.finishedAt = Instant.now();
    duels.save(d);
    redis.delete(List.of("mm:user:" + d.player1, "mm:user:" + d.player2));

    events.publish("duel", Map.of(
        "duelId", d.id,
        "status", "FINISHED",
        "winner", winner,
        "winnerElo", r[0],
        "loserElo", r[1]
    ));
  }

  public Optional<Duel> get(Long id) {
    return duels.findById(id);
  }

  public List<Map<String, Object>> top(int n) {
    var out = new ArrayList<Map<String, Object>>();
    int rank = 1;
    var set = redis.opsForZSet().reverseRangeWithScores(RATING, 0, n - 1);
    if (set != null && !set.isEmpty()) {
      for (var t : set) {
        int elo = t.getScore() == null ? 1000 : t.getScore().intValue();
        String classTag = users.findByUsername(t.getValue()).map(u -> u.classTag).orElse("PTIT");
        out.add(Map.of(
            "rank", rank++,
            "user", t.getValue(),
            "rating", elo,
            "rankTier", Elo.rankTier(elo),
            "classTag", classTag
        ));
      }
      return out;
    }
    for (ArenaUser u : users.findTop20ByOrderByEloDesc()) {
      out.add(Map.of(
          "rank", rank++,
          "user", u.username,
          "rating", u.elo,
          "rankTier", Elo.rankTier(u.elo),
          "classTag", u.classTag
      ));
    }
    return out;
  }
}
