package com.example.creditappservice.repository;

import com.example.creditappservice.model.LoanApp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanAppRepository extends JpaRepository<LoanApp, Long> {
}
