package com.ptit.arena.judge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.worker.enabled", havingValue = "true")
public class KafkaJudgeConsumer {
  private static final Logger log = LoggerFactory.getLogger(KafkaJudgeConsumer.class);
  private final JudgeWorker worker;

  public KafkaJudgeConsumer(JudgeWorker worker) {
    this.worker = worker;
  }

  @KafkaListener(
      topics = "${app.queue.topic}",
      groupId = "${spring.kafka.consumer.group-id}",
      autoStartup = "#{'${app.queue.mode:redis}' == 'kafka'}"
  )
  void consume(String payload) {
    try {
      worker.judge(Long.valueOf(payload.trim()));
    } catch (Exception e) {
      log.error("kafka judge error for payload {}", payload, e);
    }
  }
}
