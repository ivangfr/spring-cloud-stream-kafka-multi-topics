package com.ivanfranchin.consumerkafka.alert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.Map;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(properties = "spring.kafka.consumer.auto-offset-reset=earliest")
@ExtendWith(OutputCaptureExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@EmbeddedKafka(topics = "spring.kafka.alert")
class AlertEventListenerTests {

  @Autowired private EmbeddedKafkaBroker embeddedKafkaBroker;

  @Autowired private JsonMapper jsonMapper;

  private static Producer<String, String> producer;

  @BeforeAll
  void setUp() {
    Map<String, Object> configs = KafkaTestUtils.producerProps(embeddedKafkaBroker);
    producer =
        new DefaultKafkaProducerFactory<>(configs, new StringSerializer(), new StringSerializer())
            .createProducer();
  }

  @AfterAll
  void shutdown() {
    producer.close();
  }

  @Test
  void testAlert(CapturedOutput output) {
    String id = "id";
    String payload = jsonMapper.writeValueAsString(new Alert(id, 1, "message"));
    producer.send(new ProducerRecord<>("spring.kafka.alert", 0, id, payload));
    producer.flush();

    await()
        .atMost(AT_MOST_DURATION)
        .pollInterval(POLL_INTERVAL_DURATION)
        .untilAsserted(() -> {
          assertThat(output).contains("Received message");
          assertThat(output).contains("TOPIC: spring.kafka.alert; PARTITION: 0; OFFSET: 0;");
          assertThat(output).contains("PAYLOAD: Alert[id=id, level=1, message=message]");
        });
  }

  private static final Duration AT_MOST_DURATION = Duration.ofSeconds(5);
  private static final Duration POLL_INTERVAL_DURATION = Duration.ofSeconds(1);
}
