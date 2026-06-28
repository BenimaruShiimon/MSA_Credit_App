package com.example.creditappservice.controller;

import com.example.creditappservice.dto.LoanAppRequest;
import com.example.creditappservice.dto.LoanAppResponse;
import com.example.creditappservice.service.LoanAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan-app")
public class LoanAppController {
    private final LoanAppService loanAppService;

    public LoanAppController(LoanAppService loanAppService) {
        this.loanAppService = loanAppService;
    }

    @PostMapping
    public ResponseEntity<LoanAppResponse> createdApp (@Valid @RequestBody LoanAppRequest request) {
        LoanAppResponse response = loanAppService.createApp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping ("/{id}")
    public ResponseEntity<LoanAppResponse> getAppStatus (@PathVariable Long id) {
        LoanAppResponse response = loanAppService.getAppStatus(id);
        return ResponseEntity.ok(response);
    }
}
