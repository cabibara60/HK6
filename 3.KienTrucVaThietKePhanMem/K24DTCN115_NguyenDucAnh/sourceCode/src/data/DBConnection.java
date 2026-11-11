package data;

import model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Kết nối dữ liệu giả lập bằng danh sách trái cây có sẵn. */
public final class DBConnection implements AutoCloseable {
    private final List<Product> products = new ArrayList<>(List.of(
            new Product(1L, "Xoài cát", new BigDecimal("45000"), 20),
            new Product(2L, "Cam sành", new BigDecimal("35000"), 12),
            new Product(3L, "Thanh long", new BigDecimal("30000"), 8)
    ));

    List<Product> products() {
        return products;
    }

    @Override
    public void close() {
        products.clear();
    }
}
