package com.joysistvi.printingapp.model;

import java.math.BigDecimal;

public class SalesReport {
    private int totalOrders;
    private BigDecimal totalSales;
    private BigDecimal paymentsCollected;
    private BigDecimal unpaidBalance;
    private BigDecimal estimatedCost;
    private BigDecimal estimatedProfit;

    public SalesReport() {
    }

    public SalesReport(int totalOrders,
            BigDecimal totalSales,
            BigDecimal paymentsCollected,
            BigDecimal unpaidBalance,
            BigDecimal estimatedCost,
            BigDecimal estimatedProfit) {
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
        this.paymentsCollected = paymentsCollected;
        this.unpaidBalance = unpaidBalance;
        this.estimatedCost = estimatedCost;
        this.estimatedProfit = estimatedProfit;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    public BigDecimal getPaymentsCollected() {
        return paymentsCollected;
    }

    public void setPaymentsCollected(BigDecimal paymentsCollected) {
        this.paymentsCollected = paymentsCollected;
    }

    public BigDecimal getUnpaidBalance() {
        return unpaidBalance;
    }

    public void setUnpaidBalance(BigDecimal unpaidBalance) {
        this.unpaidBalance = unpaidBalance;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public BigDecimal getEstimatedProfit() {
        return estimatedProfit;
    }

    public void setEstimatedProfit(BigDecimal estimatedProfit) {
        this.estimatedProfit = estimatedProfit;
    }
}
