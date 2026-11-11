package data;

import model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ProductRepositoryImpl implements ProductRepository {
    private final DBConnection connection;

    public ProductRepositoryImpl(DBConnection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Product product) {
        if (findById(product.getId()).isPresent()) {
            throw new IllegalArgumentException("Mã sản phẩm đã tồn tại: " + product.getId());
        }
        connection.products().add(product);
    }

    @Override
    public Optional<Product> findById(long id) {
        return connection.products().stream()
                .filter(product -> Objects.equals(product.getId(), id))
                .findFirst();
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(connection.products());
    }

    @Override
    public void update(Product product) {
        for (int index = 0; index < connection.products().size(); index++) {
            if (Objects.equals(connection.products().get(index).getId(), product.getId())) {
                connection.products().set(index, product);
                return;
            }
        }
        throw new IllegalArgumentException("Không tìm thấy sản phẩm: " + product.getId());
    }
}
