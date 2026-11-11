package data;

import model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);
    Optional<Product> findById(long id);
    List<Product> findAll();
    void update(Product product);
}
