package com.ptit.arena.queue;

import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.queue.mode", havingValue = "redis", matchIfMissing = true)
public class RedisSubmissionQueue implements SubmissionQueue {
  private static final String KEY = "queue:submissions";
  private final StringRedisTemplate redis;

  public RedisSubmissionQueue(StringRedisTemplate redis) {
    this.redis = redis;
  }

  @Override
  public void push(Long id) {
    redis.opsForList().leftPush(KEY, id.toString());
  }

  public Long pop() {
    String v = redis.opsForList().rightPop(KEY, Duration.ofSeconds(5));
    return v == null ? null : Long.valueOf(v);
  }
}
