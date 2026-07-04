package com.atm.service;

import com.atm.entity.Account;
import com.atm.entity.Transaction;
import com.atm.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private AtmMachineService atmMachineService;
    
    /**
     * 创建账户
     */
    public Account createAccount(String cardNumber) {
        Account account = new Account();
        account.setCardNumber(cardNumber);
        account.setBalance(BigDecimal.ZERO);
        return accountRepository.save(account);
    }
    
    /**
     * 根据卡号查找账户
     */
    public Optional<Account> findByCardNumber(String cardNumber) {
        return accountRepository.findByCardNumber(cardNumber);
    }
    
    /**
     * 检查账户是否存在
     */
    public boolean existsByCardNumber(String cardNumber) {
        return accountRepository.existsByCardNumber(cardNumber);
    }
    
    /**
     * 更新账户卡号
     */
    public Account updateCardNumber(String oldCardNumber, String newCardNumber) {
        Optional<Account> accountOpt = accountRepository.findByCardNumber(oldCardNumber);
        if (!accountOpt.isPresent()) {
            throw new RuntimeException("账户不存在");
        }
        
        Account account = accountOpt.get();
        account.setCardNumber(newCardNumber);
        return accountRepository.save(account);
    }
    
    /**
     * 存款
     */
    public Account deposit(String cardNumber, BigDecimal amount, String atmMachineCode) {
        Optional<Account> accountOpt = accountRepository.findByCardNumber(cardNumber);
        if (!accountOpt.isPresent()) {
            throw new RuntimeException("账户不存在");
        }
        
        Account account = accountOpt.get();
        BigDecimal currentBalance = account.getBalance();
        account.setBalance(currentBalance.add(amount));
        
        // 更新ATM机余额
        Optional<com.atm.entity.AtmMachine> atmMachineOpt = atmMachineService.findByMachineCode(atmMachineCode);
        if (atmMachineOpt.isPresent()) {
            atmMachineService.updateBalance(atmMachineOpt.get(), amount, Transaction.TransactionType.DEPOSIT);
        }
        
        Account updatedAccount = accountRepository.save(account);
        
        // 记录交易
        Transaction transaction = new Transaction();
        transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(currentBalance);
        transaction.setBalanceAfter(updatedAccount.getBalance());
        transaction.setFromCard(cardNumber);
        transaction.setAtmMachineCode(atmMachineCode);
        transaction.setDescription("存款");
        transactionService.createTransaction(transaction);
        
        return updatedAccount;
    }
    
    /**
     * 取款
     */
    public Account withdraw(String cardNumber, BigDecimal amount, String atmMachineCode) {
        Optional<Account> accountOpt = accountRepository.findByCardNumber(cardNumber);
        if (!accountOpt.isPresent()) {
            throw new RuntimeException("账户不存在");
        }
        
        Account account = accountOpt.get();
        BigDecimal currentBalance = account.getBalance();
        
        // 检查余额是否足够
        if (currentBalance.compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }
        
        // 检查ATM机是否有足够现金
        Optional<com.atm.entity.AtmMachine> atmMachineOpt = atmMachineService.findByMachineCode(atmMachineCode);
        if (!atmMachineOpt.isPresent()) {
            throw new RuntimeException("ATM机不存在");
        }
        
        if (!atmMachineService.hasSufficientBalance(atmMachineOpt.get(), amount)) {
            throw new RuntimeException("ATM机余额不足");
        }
        
        // 执行取款操作
        account.setBalance(currentBalance.subtract(amount));
        
        // 更新ATM机余额
        atmMachineService.updateBalance(atmMachineOpt.get(), amount, Transaction.TransactionType.WITHDRAW);
        
        Account updatedAccount = accountRepository.save(account);
        
        // 记录交易
        Transaction transaction = new Transaction();
        transaction.setTransactionType(Transaction.TransactionType.WITHDRAW);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(currentBalance);
        transaction.setBalanceAfter(updatedAccount.getBalance());
        transaction.setFromCard(cardNumber);
        transaction.setAtmMachineCode(atmMachineCode);
        transaction.setDescription("取款");
        transactionService.createTransaction(transaction);
        
        return updatedAccount;
    }
}