package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    private Customer saved;
    private final CustomerService customers = new CustomerServiceImpl(new CustomerRepositoryImpl(null) {
        @Override public boolean save(Customer value) { saved = value; return true; }
        @Override public boolean update(Customer value) { saved = value; return true; }
        @Override public java.util.List<Customer> searchByName(String text) {
            return saved.getName().contains(text) ? java.util.List.of(saved) : java.util.List.of();
        }
    });

    @Test
    void trimsNamesAndAllowsMissingPhone() {
        assertTrue(customers.createCustomer(" Ana ", null));
        assertEquals("Ana", saved.getName());
        assertEquals("", saved.getContactNumber());
    }

    @Test
    void rejectsEmptyOrLongName() {
        assertFalse(customers.createCustomer(null, ""));
        assertFalse(customers.createCustomer("  ", ""));
        assertFalse(customers.createCustomer("A".repeat(101), ""));
        assertNull(saved);
    }

    @Test
    void checksPhoneLength() {
        assertTrue(customers.createCustomer("Ana", "0".repeat(20)));
        assertFalse(customers.createCustomer("Ana", "0".repeat(21)));
    }

    @Test
    void updatesTheSelectedCustomer() {
        assertFalse(customers.updateCustomer(0, "Ana", ""));
        assertTrue(customers.updateCustomer(4, "Ana", " 09123 "));
        assertEquals(4, saved.getId());
        assertEquals("09123", saved.getContactNumber());
    }

    @Test
    void trimsSearchText() {
        customers.createCustomer("Ana Cruz", "");
        assertEquals(1, customers.search(" Cruz ").size());
        assertTrue(customers.search("Lee").isEmpty());
    }
}
