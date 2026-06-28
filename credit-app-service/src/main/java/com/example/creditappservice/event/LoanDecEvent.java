package com.example.creditappservice.event;

import com.example.creditappservice.model.CreditApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanDecEvent implements Serializable {
    private Long appId;
    private CreditApprovalStatus decision;
}
