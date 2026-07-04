package com.atm.repository;

import com.atm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByCardNumber(String cardNumber);
    boolean existsByUsername(String username);
    boolean existsByCardNumber(String cardNumber);
}