package com.abc.fraud.controller;

import com.abc.fraud.model.Transaction;
import com.abc.fraud.repository.TransactionRepository;
import com.abc.fraud.service.FraudDetectionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository repo;
    private final FraudDetectionService fraudService;

    public TransactionController(TransactionRepository repo, FraudDetectionService fraudService) {
        this.repo = repo;
        this.fraudService = fraudService;
    }

    @PostMapping
public Transaction addTransaction(@RequestBody Transaction tx) {
    boolean fraudulent = fraudService.isFraudulent(tx);
    tx.setFlagged(fraudulent);
    repo.save(tx);
    return tx; // ✅ return the saved transaction
}


    @GetMapping
    public List<Transaction> getAll() {
        return repo.findAll();
    }
}

