package com.atm.service;

import com.atm.entity.AtmMachine;
import com.atm.entity.Transaction;
import com.atm.repository.AtmMachineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AtmMachineService {
    
    @Autowired
    private AtmMachineRepository atmMachineRepository;
    
    public AtmMachine createAtmMachine(String machineCode, String location, BigDecimal initialBalance) {
        AtmMachine atmMachine = new AtmMachine();
        atmMachine.setMachineCode(machineCode);
        atmMachine.setLocation(location);
        atmMachine.setBalance(initialBalance);
        return atmMachineRepository.save(atmMachine);
    }
    
    public Optional<AtmMachine> findById(Long id) {
        return atmMachineRepository.findById(id);
    }
    
    public Optional<AtmMachine> findByMachineCode(String machineCode) {
        return atmMachineRepository.findByMachineCode(machineCode);
    }
    
    public List<AtmMachine> findAllMachines() {
        return atmMachineRepository.findAll();
    }
    
    public AtmMachine updateAtmMachine(AtmMachine atmMachine) {
        return atmMachineRepository.save(atmMachine);
    }
    
    public void deleteAtmMachine(Long id) {
        atmMachineRepository.deleteById(id);
    }
    
    public boolean existsByMachineCode(String machineCode) {
        return atmMachineRepository.existsByMachineCode(machineCode);
    }
    
    /**
     * 检查ATM机是否有足够余额
     */
    public boolean hasSufficientBalance(AtmMachine atmMachine, BigDecimal amount) {
        return atmMachine.getBalance().compareTo(amount) >= 0;
    }
    
    /**
     * 更新ATM机余额
     */
    public AtmMachine updateBalance(AtmMachine atmMachine, BigDecimal amount, Transaction.TransactionType type) {
        BigDecimal currentBalance = atmMachine.getBalance();
        if (type == Transaction.TransactionType.WITHDRAW) {
            atmMachine.setBalance(currentBalance.subtract(amount));
        } else if (type == Transaction.TransactionType.DEPOSIT) {
            atmMachine.setBalance(currentBalance.add(amount));
        }
        return atmMachineRepository.save(atmMachine);
    }
}