package com.atm.config;

import com.atm.entity.User;
import com.atm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 检查是否存在admin用户，如果不存在则创建
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin"); // 管理员密码为admin，明文存储
            admin.setRealName("系统管理员");
            admin.setCardNumber("ADMIN001");
            admin.setPhone("13800138000");
            admin.setRole("ADMIN"); // 设置为管理员角色
            userRepository.save(admin);
            System.out.println("默认管理员用户已创建: admin/admin");
        }
    }
}