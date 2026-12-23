package com.joysistvi.printingapp.repository;

import java.math.BigDecimal;

public interface ReportRepository {
    int countOrders();
    BigDecimal sumSales();
    BigDecimal sumPayments();
    BigDecimal sumEstimatedCost();
}
