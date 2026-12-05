package com.ptit.arena.queue;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.queue.mode", havingValue = "kafka")
public class KafkaSubmissionQueue implements SubmissionQueue {
  private final KafkaTemplate<String, String> kafka;
  private final String topic;

  public KafkaSubmissionQueue(KafkaTemplate<String, String> kafka, @Value("${app.queue.topic}") String topic) {
    this.kafka = kafka;
    this.topic = topic;
  }

  @Override
  public void push(Long id) {
    kafka.send(topic, id.toString(), id.toString());
  }
}
