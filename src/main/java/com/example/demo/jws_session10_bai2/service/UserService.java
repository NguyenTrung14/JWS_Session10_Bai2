package com.example.demo.jws_session10_bai2.service;

import com.example.demo.jws_session10_bai2.dto.CreateUserRequest;
import com.example.demo.jws_session10_bai2.dto.UserResponse;
import com.example.demo.jws_session10_bai2.entity.User;
import com.example.demo.jws_session10_bai2.exception.BusinessException;
import com.example.demo.jws_session10_bai2.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        try {
            validateCreateUserRequest(request);
            String email = request.email().trim();

            if (userRepository.existsByEmail(email)) {
                throw new BusinessException(HttpStatus.CONFLICT, "Email da ton tai");
            }

            User user = userRepository.save(new User(request.username().trim(), email));
            log.info("Created user successfully: userId={}, username={}, email={}",
                    user.getId(), user.getUsername(), user.getEmail());
            return toResponse(user);
        } catch (BusinessException exception) {
            log.warn("Create user failed: {}", exception.getMessage());
            throw exception;
        } catch (Exception exception) {
            log.error("System error while creating user", exception);
            throw exception;
        }
    }

    private void validateCreateUserRequest(CreateUserRequest request) {
        if (request == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Request khong hop le");
        }
        if (isBlank(request.username())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Username khong duoc de trong");
        }
        if (isBlank(request.email())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Email khong duoc de trong");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}
