package com.example.demo.jws_session10_bai2.repository;

import com.example.demo.jws_session10_bai2.entity.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
