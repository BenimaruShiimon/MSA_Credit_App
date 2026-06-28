package com.example.creditdecisionservice.event;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanAppCreatedEvent implements Serializable {
    private Long appId;
    private BigDecimal amount;
    private Integer termMonths;
    private BigDecimal income;
    private BigDecimal currentDebtLoad;
    private Integer creditScore;
}
