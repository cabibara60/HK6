package service;

import model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Product createProduct(long id, String name, BigDecimal price, int stockQuantity);
    List<Product> getProducts();
    Product reserveStock(long productId, int quantity);
}
