package com.atm.controller;

import com.atm.config.AdminOnly;
import com.atm.entity.User;
import com.atm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.findByUsername(credentials.get("username"));
            
            if (userOpt.isPresent() && 
                credentials.get("password").equals(userOpt.get().getPassword())) {
                User user = userOpt.get();
                
                // 创建返回用户信息，但不包含密码
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("username", user.getUsername());
                userInfo.put("realName", user.getRealName());
                userInfo.put("cardNumber", user.getCardNumber());
                userInfo.put("phone", user.getPhone());
                userInfo.put("role", user.getRole());
                
                response.put("success", true);
                response.put("message", "登录成功");
                response.put("data", userInfo);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "用户名或密码错误");
                return ResponseEntity.status(401).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "登录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        
        // 检查用户名是否已存在
        if (userService.existsByUsername(user.getUsername())) {
            response.put("success", false);
            response.put("message", "用户名已存在");
            return ResponseEntity.badRequest().body(response);
        }
        
        // 检查卡号是否已存在
        if (userService.existsByCardNumber(user.getCardNumber())) {
            response.put("success", false);
            response.put("message", "卡号已存在");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            // 设置新用户为普通用户角色，防止直接注册为管理员
            user.setRole("USER");
            User newUser = userService.createUser(
                user.getUsername(), 
                user.getRealName(), 
                user.getCardNumber(), 
                user.getPhone()
            );
            
            response.put("success", true);
            response.put("message", "用户注册成功，默认密码为123456");
            response.put("data", newUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "注册用户失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping
    @AdminOnly
    public ResponseEntity<?> createUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        
        // 检查用户名是否已存在
        if (userService.existsByUsername(user.getUsername())) {
            response.put("success", false);
            response.put("message", "用户名已存在");
            return ResponseEntity.badRequest().body(response);
        }
        
        // 检查卡号是否已存在
        if (userService.existsByCardNumber(user.getCardNumber())) {
            response.put("success", false);
            response.put("message", "卡号已存在");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            User newUser = userService.createUser(
                user.getUsername(), 
                user.getRealName(), 
                user.getCardNumber(), 
                user.getPhone()
            );
            
            response.put("success", true);
            response.put("message", "用户创建成功，默认密码为123456");
            response.put("data", newUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建用户失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping
    @AdminOnly
    public ResponseEntity<?> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<User> users = userService.findAllUsers();
            response.put("success", true);
            response.put("data", users);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> user = userService.findById(id);
        
        if (user.isPresent()) {
            response.put("success", true);
            response.put("data", user.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.notFound().build();
        }
    }
    
    // 普通用户更新自己信息的接口
    @PutMapping("/profile/{id}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long id, 
                                              @RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        String originalPassword = (String) payload.get("originalPassword");
        User userDetails = new User();
        userDetails.setUsername((String) payload.get("username"));
        userDetails.setRealName((String) payload.get("realName"));
        userDetails.setCardNumber((String) payload.get("cardNumber"));
        userDetails.setPhone((String) payload.get("phone"));
        
        try {
            User updatedUser = userService.updateUserWithPasswordCheck(id, userDetails, originalPassword);
            response.put("success", true);
            response.put("message", "用户信息更新成功");
            response.put("data", updatedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 用户修改密码接口
    @PutMapping("/password/{id}")
    public ResponseEntity<?> changePassword(@PathVariable Long id,
                                          @RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String currentPassword = payload.get("currentPassword");
        String newPassword = payload.get("newPassword");
        
        try {
            User user = userService.changePassword(id, currentPassword, newPassword);
            response.put("success", true);
            response.put("message", "密码修改成功");
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PutMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> optionalUser = userService.findById(id);
        
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            // 检查用户名是否已存在（排除当前用户）
            if (!user.getUsername().equals(userDetails.getUsername()) && 
                userService.existsByUsername(userDetails.getUsername())) {
                response.put("success", false);
                response.put("message", "用户名已存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查卡号是否已存在（排除当前用户）
            if (!user.getCardNumber().equals(userDetails.getCardNumber()) && 
                userService.existsByCardNumber(userDetails.getCardNumber())) {
                response.put("success", false);
                response.put("message", "卡号已存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            user.setUsername(userDetails.getUsername());
            user.setRealName(userDetails.getRealName());
            user.setCardNumber(userDetails.getCardNumber());
            user.setPhone(userDetails.getPhone());
            
            User updatedUser = userService.updateUser(user);
            
            response.put("success", true);
            response.put("message", "用户更新成功");
            response.put("data", updatedUser);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @AdminOnly
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            userService.deleteUser(id);
            response.put("success", true);
            response.put("message", "用户删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}