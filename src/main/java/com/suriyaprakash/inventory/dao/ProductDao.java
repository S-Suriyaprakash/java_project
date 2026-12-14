package com.suriyaprakash.inventory.dao;

import com.suriyaprakash.inventory.db.Database;
import com.suriyaprakash.inventory.model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data access layer. All SQL is parameterized to avoid SQL injection. */
public class ProductDao {
    private static final String COLUMNS = "id, name, category, quantity, price, reorder_level, created_at";

    public List<Product> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM products ORDER BY name COLLATE NOCASE";
        List<Product> products = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) products.add(map(rs));
        }
        return products;
    }

    public Optional<Product> findById(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    public int insert(Product product) throws SQLException {
        String sql = "INSERT INTO products(name, category, quantity, price, reorder_level) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, product);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { return keys.next() ? keys.getInt(1) : -1; }
        }
    }

    public boolean update(Product product) throws SQLException {
        String sql = "UPDATE products SET name=?, category=?, quantity=?, price=?, reorder_level=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, product); ps.setInt(6, product.getId()); return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() == 1;
        }
    }

    private void bind(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName()); ps.setString(2, p.getCategory()); ps.setInt(3, p.getQuantity());
        ps.setBigDecimal(4, p.getPrice()); ps.setInt(5, p.getReorderLevel());
    }

    private Product map(ResultSet rs) throws SQLException {
        String created = rs.getString("created_at");
        LocalDateTime createdAt;
        try { createdAt = LocalDateTime.parse(created.replace(' ', 'T')); }
        catch (RuntimeException ex) { createdAt = LocalDateTime.now(); }
        return new Product(rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                rs.getInt("quantity"), new BigDecimal(rs.getString("price")), rs.getInt("reorder_level"), createdAt);
    }
}
