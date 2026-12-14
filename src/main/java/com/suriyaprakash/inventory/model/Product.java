package com.suriyaprakash.inventory.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Domain model representing one inventory item. */
public class Product {
    private final int id;
    private String name;
    private String category;
    private int quantity;
    private BigDecimal price;
    private int reorderLevel;
    private final LocalDateTime createdAt;

    public Product(int id, String name, String category, int quantity, BigDecimal price, int reorderLevel, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public int getReorderLevel() { return reorderLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public BigDecimal getStockValue() { return price.multiply(BigDecimal.valueOf(quantity)); }
    public boolean isLowStock() { return quantity <= reorderLevel; }
}
