package com.example.creditdecisionservice.event;

import com.example.creditdecisionservice.model.DesStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanDecisionEvent implements Serializable {
    private Long appId;
    private DesStatus decision;
}
