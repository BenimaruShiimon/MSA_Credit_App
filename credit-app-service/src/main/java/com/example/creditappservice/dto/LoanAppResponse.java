package com.example.creditappservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import com.example.creditappservice.model.CreditApprovalStatus;

@Getter
@AllArgsConstructor
public class LoanAppResponse {
    private Long id;
    private CreditApprovalStatus status;
}
