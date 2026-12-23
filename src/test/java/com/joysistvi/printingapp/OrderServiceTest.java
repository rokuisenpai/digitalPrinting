package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    private final BigDecimal zero = BigDecimal.ZERO;
    private final Service shirt = new Service(1, "T-Shirt", new BigDecimal("150"), new BigDecimal("100"), false);
    private final ServiceOption size = new ServiceOption(1, 1, "SIZE", "Large", zero, zero, false);
    private final ServiceOption fabric = new ServiceOption(2, 1, "MATERIAL", "Cotton", zero, zero, false);
    private final ServiceOption print = new ServiceOption(3, 1, "PRINT_TYPE", "DTF",
            new BigDecimal("50"), new BigDecimal("30"), false);
    private Order saved;
    private BigDecimal paid = zero;

    private final OrderRepository records = new OrderRepositoryImpl(null) {
        @Override public boolean save(Order value) {
            saved = value;
            saved.setId(1);
            return true;
        }
        @Override public Order findById(int id) { return id == 1 ? saved : null; }
        @Override public boolean updateStatus(int id, String status) {
            saved.setStatus(status);
            return true;
        }
    };
    private final CatalogService catalog = new CatalogServiceImpl(new ServiceRepositoryImpl(null) {
        @Override public Service findServiceById(int id) { return shirt; }
        @Override public ServiceOption findOptionById(int id) {
            return switch (id) {
                case 1 -> size;
                case 2 -> fabric;
                case 3 -> print;
                default -> null;
            };
        }
    });
    private final PaymentService payments = new PaymentServiceImpl(new PaymentRepositoryImpl(null) {
        @Override public BigDecimal getTotalPaid(int id) { return paid; }
    }, records);
    private final OrderService orders = new OrderServiceImpl(records, catalog, payments);

    private boolean buy(int quantity) {
        return orders.createOrder(1, 1, 1, 1, 2, 3, quantity);
    }

    @Test
    void pricesTenShirtsAndKeepsOriginalAmounts() {
        assertTrue(buy(10));
        shirt.setBasePrice(new BigDecimal("999"));
        print.setAddCost(zero);
        assertEquals(new BigDecimal("200"), saved.getUnitPrice());
        assertEquals(new BigDecimal("130"), saved.getUnitCost());
        assertEquals(new BigDecimal("2000"), saved.getTotalAmount());
        assertEquals("PENDING", saved.getStatus());
    }

    @Test
    void addsEveryOptionWithoutRounding() {
        size.setAddPrice(new BigDecimal("0.10"));
        fabric.setAddPrice(new BigDecimal("0.20"));
        size.setAddCost(new BigDecimal("0.05"));
        fabric.setAddCost(new BigDecimal("0.06"));
        assertTrue(buy(3));
        assertEquals(new BigDecimal("600.90"), saved.getTotalAmount());
        assertEquals(new BigDecimal("130.11"), saved.getUnitCost());
    }

    @Test
    void rejectsInvalidQuantitiesAndOverflow() {
        assertFalse(buy(0));
        assertFalse(buy(-1));
        assertFalse(buy(Integer.MAX_VALUE));
        assertNull(saved);
    }

    @Test
    void rejectsMissingSwappedAndForeignOptions() {
        assertFalse(orders.createOrder(1, 1, 1, 9, 2, 3, 10));
        assertFalse(orders.createOrder(1, 1, 1, 2, 1, 3, 10));
        size.setServiceId(2);
        assertFalse(buy(10));
        assertNull(saved);
    }

    @Test
    void rejectsArchivedProductsAndOptions() {
        shirt.setArchived(true);
        assertFalse(buy(1));
        shirt.setArchived(false);
        print.setArchived(true);
        assertFalse(buy(1));
    }

    @Test
    void preventsSkippingOrReversingStatus() {
        assertTrue(buy(10));
        assertFalse(orders.updateStatus(1, "READY"));
        assertTrue(orders.updateStatus(1, "PRINTING"));
        assertFalse(orders.updateStatus(1, "PENDING"));
        assertEquals("PRINTING", saved.getStatus());
    }

    @Test
    void requiresFullPaymentToClaim() {
        assertTrue(buy(10));
        assertTrue(orders.updateStatus(1, "PRINTING"));
        assertTrue(orders.updateStatus(1, "READY"));
        paid = new BigDecimal("1999.99");
        assertFalse(orders.updateStatus(1, "CLAIMED"));
        paid = new BigDecimal("2000.00");
        assertTrue(orders.updateStatus(1, "CLAIMED"));
        assertFalse(orders.updateStatus(1, "CLAIMED"));
    }

    @Test
    void blocksChangesToArchivedOrders() {
        assertTrue(buy(1));
        saved.setArchived(true);
        assertFalse(orders.updateStatus(1, "PRINTING"));
    }
}
