package com.atm.controller;

import com.atm.config.AdminOnly;
import com.atm.entity.AtmMachine;
import com.atm.service.AtmMachineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/atm-machines")
@CrossOrigin(origins = "http://localhost:5173")
public class AtmMachineController {
    
    @Autowired
    private AtmMachineService atmMachineService;
    
    @PostMapping
    @AdminOnly
    public ResponseEntity<?> createAtmMachine(@RequestBody AtmMachine atmMachine) {
        Map<String, Object> response = new HashMap<>();
        
        // 检查ATM机编号是否已存在
        if (atmMachineService.existsByMachineCode(atmMachine.getMachineCode())) {
            response.put("success", false);
            response.put("message", "ATM机编号已存在");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            AtmMachine newAtmMachine = atmMachineService.createAtmMachine(
                atmMachine.getMachineCode(),
                atmMachine.getLocation(),
                atmMachine.getBalance() != null ? atmMachine.getBalance() : BigDecimal.ZERO
            );
            
            response.put("success", true);
            response.put("message", "ATM机创建成功");
            response.put("data", newAtmMachine);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建ATM机失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping
    @AdminOnly
    public ResponseEntity<?> getAllAtmMachines() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<AtmMachine> machines = atmMachineService.findAllMachines();
            response.put("success", true);
            response.put("data", machines);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取ATM机列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> getAtmMachineById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        Optional<AtmMachine> atmMachine = atmMachineService.findById(id);
        
        if (atmMachine.isPresent()) {
            response.put("success", true);
            response.put("data", atmMachine.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "ATM机不存在");
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> updateAtmMachine(@PathVariable Long id, @RequestBody AtmMachine machineDetails) {
        Map<String, Object> response = new HashMap<>();
        Optional<AtmMachine> optionalAtmMachine = atmMachineService.findById(id);
        
        if (optionalAtmMachine.isPresent()) {
            AtmMachine atmMachine = optionalAtmMachine.get();
            
            // 检查ATM机编号是否已存在（排除当前ATM机）
            if (!atmMachine.getMachineCode().equals(machineDetails.getMachineCode()) && 
                atmMachineService.existsByMachineCode(machineDetails.getMachineCode())) {
                response.put("success", false);
                response.put("message", "ATM机编号已存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            atmMachine.setMachineCode(machineDetails.getMachineCode());
            atmMachine.setLocation(machineDetails.getLocation());
            atmMachine.setBalance(machineDetails.getBalance());
            
            AtmMachine updatedAtmMachine = atmMachineService.updateAtmMachine(atmMachine);
            
            response.put("success", true);
            response.put("message", "ATM机更新成功");
            response.put("data", updatedAtmMachine);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "ATM机不存在");
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> deleteAtmMachine(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            atmMachineService.deleteAtmMachine(id);
            response.put("success", true);
            response.put("message", "ATM机删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除ATM机失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}