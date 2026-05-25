package com.example.demo.jws_session10_bai2.service;

import com.example.demo.jws_session10_bai2.dto.CreateOrderRequest;
import com.example.demo.jws_session10_bai2.dto.OrderResponse;
import com.example.demo.jws_session10_bai2.entity.Order;
import com.example.demo.jws_session10_bai2.entity.User;
import com.example.demo.jws_session10_bai2.exception.BusinessException;
import com.example.demo.jws_session10_bai2.repository.OrderRepository;
import com.example.demo.jws_session10_bai2.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Long userId = request == null ? null : request.userId();

        try {
            validateCreateOrderRequest(request);
            User user = userRepository.findById(request.userId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Khong tim thay user"));

            Order order = orderRepository.save(new Order(user, request.totalAmount()));
            log.info("Created order successfully: orderId={}, userId={}, totalAmount={}, status={}",
                    order.getId(), user.getId(), order.getTotalAmount(), order.getStatus());
            return toResponse(order);
        } catch (BusinessException exception) {
            log.warn("Create order failed for userId={}: {}", userId, exception.getMessage());
            throw exception;
        } catch (Exception exception) {
            log.error("System error while creating order for userId={}", userId, exception);
            throw exception;
        }
    }

    private void validateCreateOrderRequest(CreateOrderRequest request) {
        if (request == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Request khong hop le");
        }
        if (request.userId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "UserId khong duoc de trong");
        }
        if (!isPositive(request.totalAmount())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TotalAmount phai lon hon 0");
        }
    }

    private boolean isPositive(Double value) {
        return value != null && !value.isNaN() && !value.isInfinite() && value > 0;
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getUser().getId(), order.getTotalAmount(), order.getStatus());
    }
}
