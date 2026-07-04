package com.atm.controller;

import com.atm.entity.Account;
import com.atm.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "http://localhost:5173")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestParam String cardNumber,
                                   @RequestParam BigDecimal amount,
                                   @RequestParam String atmMachineCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Account account = accountService.deposit(cardNumber, amount, atmMachineCode);
            response.put("success", true);
            response.put("message", "存款成功");
            response.put("data", account);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "存款失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestParam String cardNumber,
                                    @RequestParam BigDecimal amount,
                                    @RequestParam String atmMachineCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Account account = accountService.withdraw(cardNumber, amount, atmMachineCode);
            response.put("success", true);
            response.put("message", "取款成功");
            response.put("data", account);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "取款失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/balance/{cardNumber}")
    public ResponseEntity<?> getBalance(@PathVariable String cardNumber) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<Account> account = accountService.findByCardNumber(cardNumber);
        if (account.isPresent()) {
            response.put("success", true);
            response.put("data", account.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "账户不存在");
            return ResponseEntity.notFound().build();
        }
    }
}