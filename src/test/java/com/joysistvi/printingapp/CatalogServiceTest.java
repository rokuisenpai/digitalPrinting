package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {
    private final BigDecimal zero = BigDecimal.ZERO;
    private Service item = new Service(1, "Mug", zero, zero, false);
    private ServiceOption option;
    private final CatalogService catalog = new CatalogServiceImpl(new ServiceRepositoryImpl(null) {
        @Override public Service findServiceById(int id) { return id == 1 ? item : null; }
        @Override public boolean saveService(Service value) { item = value; return true; }
        @Override public boolean saveOption(ServiceOption value) { option = value; return true; }
        @Override public ServiceOption findOptionById(int id) { return option; }
        @Override public boolean updateOption(ServiceOption value) { option = value; return true; }
    });

    @Test
    void acceptsExactDatabaseLimit() {
        BigDecimal max = new BigDecimal("99999999.99");
        assertTrue(catalog.addService(" Shirt ", max, zero));
        assertEquals("Shirt", item.getName());
        assertEquals(max, item.getBasePrice());
    }

    @Test
    void rejectsInvalidMoney() {
        assertFalse(catalog.addService("A", zero, new BigDecimal("-1")));
        assertFalse(catalog.addService("A", new BigDecimal("1.001"), zero));
        assertFalse(catalog.addService("A", new BigDecimal("100000000"), zero));
        assertFalse(catalog.addService("A", null, zero));
    }

    @Test
    void acceptsOnlyDefinedOptionTypes() {
        for (String type : java.util.List.of("SIZE", "MATERIAL", "PRINT_TYPE")) {
            assertTrue(catalog.addOption(1, type, "Sample", zero, zero));
            assertEquals(type, option.getOptionType());
        }
        assertFalse(catalog.addOption(1, "OTHER", "Sample", zero, zero));
    }

    @Test
    void blocksUnavailableParentService() {
        assertFalse(catalog.addOption(9, "SIZE", "Large", zero, zero));
        item.setArchived(true);
        assertFalse(catalog.addOption(1, "SIZE", "Large", zero, zero));
        assertNull(option);
    }

    @Test
    void keepsParentAndTypeWhenEditing() {
        catalog.addOption(1, "SIZE", "Large", zero, zero);
        assertTrue(catalog.updateOption(3, "XL", BigDecimal.TEN, zero));
        assertEquals(1, option.getServiceId());
        assertEquals("SIZE", option.getOptionType());
        assertEquals("XL", option.getName());
    }
}
