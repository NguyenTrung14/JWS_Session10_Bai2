package com.example.demo.jws_session10_bai2.service;

import com.example.demo.jws_session10_bai2.dto.PaymentRequest;
import com.example.demo.jws_session10_bai2.dto.PaymentResponse;
import com.example.demo.jws_session10_bai2.entity.Order;
import com.example.demo.jws_session10_bai2.entity.User;
import com.example.demo.jws_session10_bai2.entity.UserAccount;
import com.example.demo.jws_session10_bai2.exception.BusinessException;
import com.example.demo.jws_session10_bai2.repository.OrderRepository;
import com.example.demo.jws_session10_bai2.repository.UserAccountRepository;
import com.example.demo.jws_session10_bai2.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final double DB_ERROR_AMOUNT = 9999D;

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            UserRepository userRepository,
            UserAccountRepository userAccountRepository,
            OrderRepository orderRepository
    ) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PaymentResponse pay(PaymentRequest request) {
        Long orderId = request == null ? null : request.orderId();
        Long userId = request == null ? null : request.userId();
        Double amount = request == null ? null : request.amount();

        try {
            validatePaymentRequest(request);

            User user = userRepository.findById(request.userId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Khong tim thay user"));
            Order order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Khong tim thay order"));

            if (!order.getUser().getId().equals(user.getId())) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "Order khong thuoc ve user thanh toan");
            }
            if (Order.STATUS_PAID.equals(order.getStatus())) {
                throw new BusinessException(HttpStatus.CONFLICT, "Order da duoc thanh toan");
            }

            UserAccount account = userAccountRepository.findByUserId(request.userId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Khong tim thay tai khoan thanh toan"));

            if (account.getBalance() < request.amount()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "So du tai khoan khong du de thanh toan");
            }

            account.setBalance(account.getBalance() - request.amount());
            if (Double.compare(request.amount(), DB_ERROR_AMOUNT) == 0) {
                throw new RuntimeException("\u0110\u1ee9t k\u1ebft n\u1ed1i DB");
            }

            order.setStatus(Order.STATUS_PAID);
            userAccountRepository.save(account);
            orderRepository.save(order);

            log.info("Payment successful: orderId={}, userId={}, amount={}, remainingBalance={}, status={}",
                    order.getId(), user.getId(), request.amount(), account.getBalance(), order.getStatus());
            return new PaymentResponse(
                    order.getId(),
                    user.getId(),
                    request.amount(),
                    account.getBalance(),
                    order.getStatus()
            );
        } catch (BusinessException exception) {
            log.warn("Payment rejected: orderId={}, userId={}, amount={}, reason={}",
                    orderId, userId, amount, exception.getMessage());
            throw exception;
        } catch (Exception exception) {
            log.error("System error while processing payment: orderId={}, userId={}, amount={}",
                    orderId, userId, amount, exception);
            throw exception;
        }
    }

    private void validatePaymentRequest(PaymentRequest request) {
        if (request == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Request khong hop le");
        }
        if (request.orderId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "OrderId khong duoc de trong");
        }
        if (request.userId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "UserId khong duoc de trong");
        }
        if (!isPositive(request.amount())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Amount phai lon hon 0");
        }
    }

    private boolean isPositive(Double value) {
        return value != null && !value.isNaN() && !value.isInfinite() && value > 0;
    }
}
