package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.SalesReport;
import com.joysistvi.printingapp.repository.ReportRepository;
import java.math.BigDecimal;

public class ReportServiceImpl implements ReportService {
    private final ReportRepository reportRepository;

    public ReportServiceImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    public SalesReport generateReport() {
        int orders = reportRepository.countOrders();
        BigDecimal sales = reportRepository.sumSales();
        BigDecimal collected = reportRepository.sumPayments();
        BigDecimal cost = reportRepository.sumEstimatedCost();
        BigDecimal unpaid = sales.subtract(collected);
        BigDecimal profit = sales.subtract(cost);
        return new SalesReport(orders, sales, collected, unpaid, cost, profit);
    }
}
