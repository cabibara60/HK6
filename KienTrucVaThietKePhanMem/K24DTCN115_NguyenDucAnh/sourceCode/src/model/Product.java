package model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entity ánh xạ khái niệm tới bảng Product.
 */
public final class Product {

    private Long id;
    private String name;
    private BigDecimal price;
    private Integer stockQuantity;

    public Product(Long id, String name, BigDecimal price, Integer stockQuantity) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.price = Objects.requireNonNull(price, "price");
        this.stockQuantity = stockQuantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void decreaseStock(Integer quantity) {
        stockQuantity -= quantity;
    }

    @Override
    public String toString() {
        return "%d | %-15s | %,10.0f VND | tồn kho: %d"
                .formatted(id, name, price, stockQuantity);
    }
}
