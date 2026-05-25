package com.example.demo.jws_session10_bai2.dto;

public record PaymentRequest(Long orderId, Long userId, Double amount) {
}
