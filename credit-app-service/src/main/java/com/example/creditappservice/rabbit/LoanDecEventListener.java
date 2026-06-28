package com.example.creditappservice.rabbit;

import com.example.creditappservice.config.RabbitMQConfig;
import com.example.creditappservice.event.LoanDecEvent;
import com.example.creditappservice.service.LoanAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanDecEventListener {
    private final LoanAppService loanAppService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void onLoanDecision(LoanDecEvent event) {
        log.info("Получено решение по заявке {} : {}", event.getAppId(), event.getDecision());
        loanAppService.updateStatus(event.getAppId(), event.getDecision());
    }
}
