package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    private SalesReport report(int count, String sales, String paid, String cost) {
        ReportRepository totals = new ReportRepositoryImpl(null) {
            @Override public int countOrders() { return count; }
            @Override public BigDecimal sumSales() { return new BigDecimal(sales); }
            @Override public BigDecimal sumPayments() { return new BigDecimal(paid); }
            @Override public BigDecimal sumEstimatedCost() { return new BigDecimal(cost); }
        };
        return new ReportServiceImpl(totals).generateReport();
    }

    @Test
    void handlesEmptyShop() {
        SalesReport data = report(0, "0", "0", "0");
        assertEquals(0, data.getTotalOrders());
        assertEquals(0, data.getEstimatedProfit().signum());
        assertEquals(0, data.getUnpaidBalance().signum());
    }

    @Test
    void usesSalesForProfitAndPaymentsForBalance() {
        SalesReport data = report(1, "2000", "1200", "1300");
        assertEquals(new BigDecimal("700"), data.getEstimatedProfit());
        assertEquals(new BigDecimal("800"), data.getUnpaidBalance());
        assertEquals(new BigDecimal("1200"), data.getPaymentsCollected());
    }

    @Test
    void preservesTotalsForMultipleOrders() {
        SalesReport data = report(3, "2153.50", "2153.50", "1391.50");
        assertEquals(3, data.getTotalOrders());
        assertEquals(new BigDecimal("2153.50"), data.getTotalSales());
        assertEquals(new BigDecimal("1391.50"), data.getEstimatedCost());
        assertEquals(new BigDecimal("762.00"), data.getEstimatedProfit());
        assertEquals(0, data.getUnpaidBalance().signum());
    }

    @Test
    void showsEstimatedLoss() {
        assertEquals(new BigDecimal("-0.01"), report(1, "5.00", "5.00", "5.01").getEstimatedProfit());
    }
}
