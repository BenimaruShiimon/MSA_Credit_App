package com.example.creditdecisionservice.rabbit;

import com.example.creditdecisionservice.config.RabbitMQConfig;
import com.example.creditdecisionservice.event.LoanDecisionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanDecisionEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(LoanDecisionEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );
        log.info("Решение по заявке {} ({}) отправлено в RabbitMQ", event.getAppId(),event.getDecision());
    }
}
