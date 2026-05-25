package com.example.demo.jws_session10_bai2.repository;

import com.example.demo.jws_session10_bai2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
