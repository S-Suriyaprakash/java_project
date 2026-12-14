package com.suriyaprakash.inventory.service;

import com.suriyaprakash.inventory.dao.ProductDao;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceValidationTest {
    private final ProductService service = new ProductService(new ProductDao());

    @Test void rejectsBlankProductNameBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("  ", "Stationery", 4, new BigDecimal("12.50"), 2));
    }

    @Test void rejectsNegativeQuantityBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Notebook", "Stationery", -1, new BigDecimal("12.50"), 2));
    }

    @Test void rejectsNegativePriceBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Notebook", "Stationery", 4, new BigDecimal("-1.00"), 2));
    }
}
