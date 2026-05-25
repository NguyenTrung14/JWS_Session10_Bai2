package com.example.demo.jws_session10_bai2.dto;

public record PaymentResponse(Long orderId, Long userId, Double paidAmount, Double remainingBalance, String orderStatus) {
}
