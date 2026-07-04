package com.atm.controller;

import com.atm.entity.Transaction;
import com.atm.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody Transaction transaction) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Transaction newTransaction = transactionService.createTransaction(transaction);
            
            response.put("success", true);
            response.put("message", "交易记录创建成功");
            response.put("data", newTransaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建交易记录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/card/{cardNumber}")
    public ResponseEntity<?> getTransactionsByCard(@PathVariable String cardNumber) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Transaction> transactions = transactionService.getTransactionsByCard(cardNumber);
            response.put("success", true);
            response.put("data", transactions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取交易记录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllTransactions() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Transaction> transactions = transactionService.getAllTransactions();
            response.put("success", true);
            response.put("data", transactions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取所有交易记录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}