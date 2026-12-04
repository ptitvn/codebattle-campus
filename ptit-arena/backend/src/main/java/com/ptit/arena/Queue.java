package com.ptit.arena;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** Hàng đợi bài nộp trên Redis List. Thay bằng Kafka/RabbitMQ sau khi MVP chạy ổn. */
@Component
class SubmissionQueue {
  private static final String KEY = "queue:submissions";
  private final StringRedisTemplate redis;
  SubmissionQueue(StringRedisTemplate redis) { this.redis = redis; }
  void push(Long id) { redis.opsForList().leftPush(KEY, id.toString()); }
  Long pop() { String v = redis.opsForList().rightPop(KEY, Duration.ofSeconds(5)); return v == null ? null : Long.valueOf(v); }
}
