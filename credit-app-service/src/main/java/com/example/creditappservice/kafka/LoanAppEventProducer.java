package com.example.creditappservice.kafka;

import com.example.creditappservice.event.LoanAppCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanAppEventProducer {
    public static final String TOPIC = "loan-app-created";
    private final KafkaTemplate<String, LoanAppCreatedEvent> kafkaTemplate;

    public void send(LoanAppCreatedEvent event) {
        kafkaTemplate.send(TOPIC, event.getAppId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Ошибка отправки события заявки от клиента {} в Kafka", event.getAppId());
                    } else {
                        log.info("Событие заявки {} отправлено в топик {} (offset {})",
                        event.getAppId(), TOPIC, result.getRecordMetadata().offset());
                    }
                });
    }
}
