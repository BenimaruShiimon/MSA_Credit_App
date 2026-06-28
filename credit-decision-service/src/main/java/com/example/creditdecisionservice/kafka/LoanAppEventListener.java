package com.example.creditdecisionservice.kafka;

import com.example.creditdecisionservice.event.LoanAppCreatedEvent;
import com.example.creditdecisionservice.event.LoanDecisionEvent;
import com.example.creditdecisionservice.model.DesStatus;
import com.example.creditdecisionservice.rabbit.LoanDecisionEventProducer;
import com.example.creditdecisionservice.service.LoanDecisionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanAppEventListener {

    private final LoanDecisionService decisionService;
    private final LoanDecisionEventProducer decisionEventProducer;

    @KafkaListener(topics = "loan-app-created", groupId = "credit-decision-service")
    public void onLoanAppCreated(LoanAppCreatedEvent event) {
        log.info("Получено событие заявки {}", event.getAppId());
        DesStatus decision = decisionService.makeDecision(event);

        LoanDecisionEvent decisionEvent = new LoanDecisionEvent(event.getAppId(), decision);
        decisionEventProducer.send(decisionEvent);
    }
}