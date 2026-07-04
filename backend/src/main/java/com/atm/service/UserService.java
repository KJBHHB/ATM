package com.atm.service;

import com.atm.entity.User;
import com.atm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AccountService accountService;
    
    public User createUser(String username, String realName, String cardNumber, String phone) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456"); // 默认密码，明文存储
        user.setRealName(realName);
        user.setCardNumber(cardNumber);
        user.setPhone(phone);
        User savedUser = userRepository.save(user);
        
        // 为用户创建账户
        if (!accountService.existsByCardNumber(cardNumber)) {
            accountService.createAccount(cardNumber);
        }
        
        return savedUser;
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }
    
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    public User updateUserWithPasswordCheck(Long userId, User userDetails, String originalPassword) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (!optionalUser.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = optionalUser.get();
        
        // 验证原始密码（明文比较）
        if (!originalPassword.equals(user.getPassword())) {
            throw new RuntimeException("原始密码不正确");
        }
        
        // 检查用户名是否已存在（排除当前用户）
        if (!user.getUsername().equals(userDetails.getUsername()) && 
            userRepository.existsByUsername(userDetails.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查卡号是否已存在（排除当前用户）
        if (!user.getCardNumber().equals(userDetails.getCardNumber()) && 
            userRepository.existsByCardNumber(userDetails.getCardNumber())) {
            // 特殊处理：如果这个卡号关联的是当前用户，则允许更新
            Optional<User> userWithSameCard = userRepository.findByCardNumber(userDetails.getCardNumber());
            if (!userWithSameCard.isPresent() || !userWithSameCard.get().getId().equals(userId)) {
                throw new RuntimeException("卡号已存在");
            }
        }
        
        user.setUsername(userDetails.getUsername());
        user.setRealName(userDetails.getRealName());
        user.setPhone(userDetails.getPhone());
        
        // 如果卡号发生变化，同时更新账户表中的卡号
        if (!user.getCardNumber().equals(userDetails.getCardNumber())) {
            accountService.updateCardNumber(user.getCardNumber(), userDetails.getCardNumber());
            user.setCardNumber(userDetails.getCardNumber());
        }
        
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = optionalUser.get();
        
        // 检查是否是admin用户
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("不能删除admin用户");
        }
        
        userRepository.deleteById(id);
    }
    
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public boolean existsByCardNumber(String cardNumber) {
        return userRepository.existsByCardNumber(cardNumber);
    }
    
    public boolean validatePassword(User user, String rawPassword) {
        return rawPassword.equals(user.getPassword());
    }
    
    public User changePassword(Long userId, String currentPassword, String newPassword) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (!optionalUser.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = optionalUser.get();
        
        // 验证当前密码是否正确
        if (!validatePassword(user, currentPassword)) {
            throw new RuntimeException("当前密码不正确");
        }
        
        // 更新密码
        user.setPassword(newPassword);
        return userRepository.save(user);
    }
}