package service;

import data.ProductRepository;
import model.Product;

import java.math.BigDecimal;
import java.util.List;

public final class ProductServiceImpl implements ProductService {
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product createProduct(long id, String name, BigDecimal price, int stockQuantity) {
        if (id <= 0) throw new IllegalArgumentException("Mã sản phẩm phải lớn hơn 0.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Tên sản phẩm không được trống.");
        if (price == null || price.signum() <= 0) throw new IllegalArgumentException("Giá phải lớn hơn 0.");
        if (stockQuantity < 0) throw new IllegalArgumentException("Tồn kho không được âm.");

        Product product = new Product(id, name.trim(), price, stockQuantity);
        repository.save(product);
        return product;
    }

    @Override
    public List<Product> getProducts() {
        return repository.findAll();
    }

    @Override
    public Product reserveStock(long productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Số lượng cần thêm phải lớn hơn 0.");

        Product product = repository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + productId));
        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException(
                    "Không đủ tồn kho cho " + product.getName()
                            + ". Yêu cầu: " + quantity
                            + ", hiện có: " + product.getStockQuantity());
        }

        product.decreaseStock(quantity);
        repository.update(product);
        return product;
    }
}
