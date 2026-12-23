package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {
    private final Order order = new Order();
    private final java.util.List<Payment> history = new java.util.ArrayList<>();
    private final PaymentService payments = new PaymentServiceImpl(new PaymentRepositoryImpl(null) {
        @Override public boolean save(Payment payment) { return history.add(payment); }
        @Override public BigDecimal getTotalPaid(int id) {
            return history.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        @Override public java.util.List<Payment> findByOrderId(int id) { return history; }
    }, new OrderRepositoryImpl(null) {
        @Override public Order findById(int id) { return id == 1 ? order : null; }
    });

    @org.junit.jupiter.api.BeforeEach
    void prepareOrder() {
        order.setId(1);
        order.setTotalAmount(new BigDecimal("2000.00"));
    }

    private boolean pay(String amount) {
        return payments.recordPayment(1, 7, new BigDecimal(amount));
    }

    @Test
    void tracksTwoPaymentsAndReceiver() {
        assertTrue(pay("1200.00"));
        assertEquals(new BigDecimal("800.00"), payments.getBalance(1));
        assertTrue(pay("800.00"));
        assertEquals(0, payments.getBalance(1).signum());
        assertEquals(2, payments.getPayments(1).size());
        assertEquals(7, history.get(0).getUserId());
        assertEquals(1, history.get(0).getOrderId());
    }

    @Test
    void preventsOneCentOverpayment() {
        assertTrue(pay("1200"));
        assertFalse(pay("800.01"));
        assertEquals(1, history.size());
        assertEquals(new BigDecimal("800.00"), payments.getBalance(1));
    }

    @Test
    void rejectsNullZeroNegativeAndFractionalCents() {
        assertFalse(pay("0"));
        assertFalse(pay("-0.01"));
        assertFalse(pay("0.001"));
        assertFalse(payments.recordPayment(1, 7, null));
        assertTrue(history.isEmpty());
    }

    @Test
    void blocksInvalidOrderOrReceiver() {
        assertFalse(payments.recordPayment(2, 7, BigDecimal.ONE));
        assertFalse(payments.recordPayment(1, 0, BigDecimal.ONE));
        order.setArchived(true);
        assertFalse(pay("1"));
        assertTrue(history.isEmpty());
    }

    @Test
    void doesNotTreatMissingOrderAsPaid() {
        assertThrows(IllegalArgumentException.class, () -> payments.getBalance(99));
    }

    @Test
    void blocksPaymentAfterFullSettlement() {
        assertTrue(pay("2000"));
        assertFalse(pay("0.01"));
    }
}
