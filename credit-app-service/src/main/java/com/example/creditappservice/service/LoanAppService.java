package com.example.creditappservice.service;

import com.example.creditappservice.dto.LoanAppRequest;
import com.example.creditappservice.dto.LoanAppResponse;
import com.example.creditappservice.event.LoanAppCreatedEvent;
import com.example.creditappservice.exception.LoanAppNFE;
import com.example.creditappservice.kafka.LoanAppEventProducer;
import com.example.creditappservice.model.CreditApprovalStatus;
import com.example.creditappservice.model.LoanApp;
import com.example.creditappservice.repository.LoanAppRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanAppService {
    private final LoanAppRepository repository;
    private final LoanAppEventProducer loanAppEventProducer;

    @Transactional
    public LoanAppResponse createApp(LoanAppRequest request) {
        LoanApp loanApp = new LoanApp();
        loanApp.setAmount(request.getAmount());
        loanApp.setTermMonths(request.getTermMonths());
        loanApp.setIncome(request.getIncome());
        loanApp.setCurrentDebtLoad(request.getCurrentDebtLoad());
        loanApp.setCreditScore(request.getCreditScore());

        LoanApp saved = repository.save(loanApp);

        LoanAppCreatedEvent event = new LoanAppCreatedEvent(
                saved.getId(),
                saved.getAmount(),
                saved.getTermMonths(),
                saved.getIncome(),
                saved.getCurrentDebtLoad(),
                saved.getCreditScore()
              );

        log.info("Отправка события для заявки ID: {}", saved.getId());
        loanAppEventProducer.send(event);

        return new LoanAppResponse(saved.getId(), saved.getStatus());
    }

    @Transactional
    public LoanAppResponse getAppStatus(Long id) {
        LoanApp loanApp = repository.findById(id)
                .orElseThrow(() -> new LoanAppNFE(id));

        log.info("Получен статус заявки ID: {} - {}", loanApp.getId(), loanApp.getStatus());

        return new LoanAppResponse(loanApp.getId(), loanApp.getStatus());
    }


    public void updateStatus(Long appId, CreditApprovalStatus newStatus) {
        LoanApp loanApp = repository.findById(appId)
                .orElseThrow(() -> new LoanAppNFE(appId));
        loanApp.setStatus(newStatus);
        repository.save(loanApp);
        log.info("Статус заявки на кредит {} обновлен на {}", appId, newStatus);
    }
}