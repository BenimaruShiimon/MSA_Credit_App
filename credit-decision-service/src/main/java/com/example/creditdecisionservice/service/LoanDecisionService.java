package com.example.creditdecisionservice.service;

import com.example.creditdecisionservice.event.LoanAppCreatedEvent;
import com.example.creditdecisionservice.model.DesStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class LoanDecisionService {

    private static final BigDecimal MAX_PAYMENT_TO_INCOME_RATIO = new BigDecimal("0.5");

    public DesStatus makeDecision(LoanAppCreatedEvent event) {
        BigDecimal monthlyPayment = event.getAmount()
                .divide(BigDecimal.valueOf(event.getTermMonths()), 2, RoundingMode.HALF_UP);

        BigDecimal totalMonthlyObligation = monthlyPayment.add(event.getCurrentDebtLoad());

        BigDecimal maxAllowedPayment = event.getIncome().multiply(MAX_PAYMENT_TO_INCOME_RATIO);

        DesStatus decision = totalMonthlyObligation.compareTo(maxAllowedPayment) <= 0
                ? DesStatus.APPROVED
                : DesStatus.REJECTED;

        log.info("Заявка {}: платёж/мес={}, текущая нагрузка={}, доход={}, максимум={}, решение={}",
                event.getAppId(), monthlyPayment, event.getCurrentDebtLoad(),
                event.getIncome(), maxAllowedPayment, decision);

        return decision;
    }
}