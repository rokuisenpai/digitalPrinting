package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import com.joysistvi.printingapp.repository.OrderRepository;
import com.joysistvi.printingapp.repository.PaymentRepository;
import java.util.List;
import java.math.BigDecimal;

public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public boolean recordPayment(int orderId, int userId, BigDecimal amount) {
        if (orderId <= 0 || userId <= 0) return invalid("Invalid order or user ID.");
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            return invalid("Enter a positive payment with at most two decimal places.");
        }
        Order order = orderRepository.findById(orderId);
        if (order == null || order.isArchived()) return invalid("Choose an active order.");
        BigDecimal balance = order.getTotalAmount().subtract(getTotalPaid(orderId));
        if (amount.compareTo(balance) > 0) return invalid("Payment exceeds the remaining balance.");
        return paymentRepository.save(new Payment(0, orderId, userId, amount, null));
    }

    @Override
    public BigDecimal getTotalPaid(int orderId) {
        return paymentRepository.getTotalPaid(orderId);
    }

    @Override
    public BigDecimal getBalance(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) throw new IllegalArgumentException("Validation Error: Order not found.");
        return order.getTotalAmount().subtract(getTotalPaid(orderId));
    }

    @Override
    public List<Payment> getPayments(int orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    private boolean invalid(String message) {
        System.out.println("Validation Error: " + message);
        return false;
    }
}
