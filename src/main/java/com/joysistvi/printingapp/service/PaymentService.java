package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Payment;
import java.util.List;
import java.math.BigDecimal;

public interface PaymentService {
    boolean recordPayment(int orderId, int userId, BigDecimal amount);

    BigDecimal getTotalPaid(int orderId);

    BigDecimal getBalance(int orderId);

    List<Payment> getPayments(int orderId);
}
