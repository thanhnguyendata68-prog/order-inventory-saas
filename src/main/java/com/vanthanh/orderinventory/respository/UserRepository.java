package com.vanthanh.orderinventory.respository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vanthanh.orderinventory.entity.User;

// Control users table - create accounts, find user by email when login and check email exist or not. 
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}