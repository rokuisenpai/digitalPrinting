package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository {
    boolean save(Payment payment);
    List<Payment> findByOrderId(int orderId);
    BigDecimal getTotalPaid(int orderId);
}
