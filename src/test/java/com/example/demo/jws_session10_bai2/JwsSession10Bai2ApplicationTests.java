package com.example.demo.jws_session10_bai2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.demo.jws_session10_bai2.dto.PaymentRequest;
import com.example.demo.jws_session10_bai2.entity.Order;
import com.example.demo.jws_session10_bai2.entity.User;
import com.example.demo.jws_session10_bai2.entity.UserAccount;
import com.example.demo.jws_session10_bai2.repository.OrderRepository;
import com.example.demo.jws_session10_bai2.repository.UserAccountRepository;
import com.example.demo.jws_session10_bai2.repository.UserRepository;
import com.example.demo.jws_session10_bai2.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JwsSession10Bai2ApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentService paymentService;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
        userAccountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void payDeductsBalanceAndMarksOrderPaid() {
        User user = userRepository.save(new User("alice", "alice-test@example.com"));
        userAccountRepository.save(new UserAccount(user, 1000D));
        Order order = orderRepository.save(new Order(user, 250D));

        paymentService.pay(new PaymentRequest(order.getId(), user.getId(), 250D));

        UserAccount account = userAccountRepository.findByUserId(user.getId()).orElseThrow();
        Order paidOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(account.getBalance()).isEqualTo(750D);
        assertThat(paidOrder.getStatus()).isEqualTo(Order.STATUS_PAID);
    }

    @Test
    void simulatedDatabaseErrorRollsBackPaymentTransaction() {
        User user = userRepository.save(new User("bob", "bob-test@example.com"));
        userAccountRepository.save(new UserAccount(user, 20000D));
        Order order = orderRepository.save(new Order(user, 9999D));

        assertThatThrownBy(() -> paymentService.pay(new PaymentRequest(order.getId(), user.getId(), 9999D)))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("\u0110\u1ee9t k\u1ebft n\u1ed1i DB");

        UserAccount account = userAccountRepository.findByUserId(user.getId()).orElseThrow();
        Order pendingOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(account.getBalance()).isEqualTo(20000D);
        assertThat(pendingOrder.getStatus()).isEqualTo(Order.STATUS_PENDING);
    }
}
