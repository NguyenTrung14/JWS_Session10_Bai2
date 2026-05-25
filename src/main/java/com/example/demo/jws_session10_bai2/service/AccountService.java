package com.example.demo.jws_session10_bai2.service;

import com.example.demo.jws_session10_bai2.dto.AccountResponse;
import com.example.demo.jws_session10_bai2.dto.CreateAccountRequest;
import com.example.demo.jws_session10_bai2.entity.User;
import com.example.demo.jws_session10_bai2.entity.UserAccount;
import com.example.demo.jws_session10_bai2.exception.BusinessException;
import com.example.demo.jws_session10_bai2.repository.UserAccountRepository;
import com.example.demo.jws_session10_bai2.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;

    public AccountService(UserRepository userRepository, UserAccountRepository userAccountRepository) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        Long userId = request == null ? null : request.userId();

        try {
            validateCreateAccountRequest(request);
            User user = userRepository.findById(request.userId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Khong tim thay user"));

            if (userAccountRepository.existsByUserId(request.userId())) {
                throw new BusinessException(HttpStatus.CONFLICT, "User da co tai khoan thanh toan");
            }

            UserAccount account = userAccountRepository.save(new UserAccount(user, request.balance()));
            log.info("Created account successfully: accountId={}, userId={}, balance={}",
                    account.getId(), user.getId(), account.getBalance());
            return toResponse(account);
        } catch (BusinessException exception) {
            log.warn("Create account failed for userId={}: {}", userId, exception.getMessage());
            throw exception;
        } catch (Exception exception) {
            log.error("System error while creating account for userId={}", userId, exception);
            throw exception;
        }
    }

    private void validateCreateAccountRequest(CreateAccountRequest request) {
        if (request == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Request khong hop le");
        }
        if (request.userId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "UserId khong duoc de trong");
        }
        if (!isPositiveOrZero(request.balance())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Balance phai lon hon hoac bang 0");
        }
    }

    private boolean isPositiveOrZero(Double value) {
        return value != null && !value.isNaN() && !value.isInfinite() && value >= 0;
    }

    private AccountResponse toResponse(UserAccount account) {
        User user = account.getUser();
        return new AccountResponse(account.getId(), user.getId(), user.getUsername(), account.getBalance());
    }
}
