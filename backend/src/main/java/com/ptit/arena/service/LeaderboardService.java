package com.ptit.arena.service;

import com.ptit.arena.model.ArenaUser;
import com.ptit.arena.repository.ArenaUserRepo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class LeaderboardService {
  private static final String GLOBAL_KEY = "leaderboard:global";
  private final StringRedisTemplate redis;
  private final ArenaUserRepo users;

  public LeaderboardService(StringRedisTemplate redis, ArenaUserRepo users) {
    this.redis = redis;
    this.users = users;
  }

  public void addScore(String user, String subject, double pts) {
    redis.opsForZSet().incrementScore(GLOBAL_KEY, user, pts);
    if (subject != null && !subject.isBlank()) {
      redis.opsForZSet().incrementScore("leaderboard:subject:" + subject, user, pts);
    }
    users.findByUsername(user).ifPresent(u ->
        redis.opsForZSet().incrementScore("leaderboard:class:" + u.classTag, user, pts));
  }

  public List<Map<String, Object>> top(int n, String subject, String classTag) {
    String key = GLOBAL_KEY;
    if (classTag != null && !classTag.isBlank()) {
      key = "leaderboard:class:" + classTag.trim().toUpperCase();
    } else if (subject != null && !subject.isBlank() && !subject.equalsIgnoreCase("ALL")) {
      key = "leaderboard:subject:" + subject.trim().toUpperCase();
    }

    var res = new ArrayList<Map<String, Object>>();
    int rank = 1;
    var set = redis.opsForZSet().reverseRangeWithScores(key, 0, n - 1);
    if (set != null) {
      for (var t : set) {
        String username = t.getValue();
        ArenaUser u = users.findByUsername(username).orElse(null);
        int elo = u != null ? u.elo : 1000;
        String cls = u != null ? u.classTag : "PTIT";
        res.add(Map.of(
            "rank", rank++,
            "user", username,
            "score", t.getScore() == null ? 0 : t.getScore().intValue(),
            "classTag", cls,
            "elo", elo,
            "rankTier", Elo.rankTier(elo)
        ));
      }
    }
    return res;
  }
}
