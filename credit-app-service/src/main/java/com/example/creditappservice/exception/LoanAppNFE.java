package com.example.creditappservice.exception;

public class LoanAppNFE extends RuntimeException {
    public LoanAppNFE(Long id) {
        super("Заявка по ID " + id + " не найдена!!!");
    }
}
