package com.suriyaprakash.inventory.service;

import com.suriyaprakash.inventory.dao.ProductDao;
import com.suriyaprakash.inventory.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Business rules and validation, independent of the user interface. */
public class ProductService {
    private final ProductDao dao;

    public ProductService(ProductDao dao) { this.dao = Objects.requireNonNull(dao); }

    public List<Product> getAllProducts() throws SQLException { return dao.findAll(); }

    public List<Product> search(String keyword) throws SQLException {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return dao.findAll().stream()
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(query)
                        || p.getCategory().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Product> getLowStockProducts() throws SQLException {
        return dao.findAll().stream().filter(Product::isLowStock).toList();
    }

    public BigDecimal getTotalInventoryValue() throws SQLException {
        return dao.findAll().stream().map(Product::getStockValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getTotalUnits() throws SQLException {
        return dao.findAll().stream().mapToInt(Product::getQuantity).sum();
    }

    public void addProduct(String name, String category, int quantity, BigDecimal price, int reorderLevel) throws SQLException {
        validate(name, category, quantity, price, reorderLevel);
        dao.insert(new Product(0, name.trim(), category.trim(), quantity, price, reorderLevel, LocalDateTime.now()));
    }

    public void updateProduct(int id, String name, String category, int quantity, BigDecimal price, int reorderLevel) throws SQLException {
        validate(name, category, quantity, price, reorderLevel);
        if (!dao.update(new Product(id, name.trim(), category.trim(), quantity, price, reorderLevel, LocalDateTime.now())))
            throw new IllegalArgumentException("The selected product no longer exists.");
    }

    public void deleteProduct(int id) throws SQLException {
        if (!dao.delete(id)) throw new IllegalArgumentException("The selected product no longer exists.");
    }

    private void validate(String name, String category, int quantity, BigDecimal price, int reorderLevel) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name is required.");
        if (name.trim().length() > 80) throw new IllegalArgumentException("Product name must be 80 characters or fewer.");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category is required.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (reorderLevel < 0) throw new IllegalArgumentException("Reorder level cannot be negative.");
    }
}
