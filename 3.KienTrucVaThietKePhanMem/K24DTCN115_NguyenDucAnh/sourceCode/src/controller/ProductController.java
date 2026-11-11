package controller;

import model.Product;
import service.ProductService;

public final class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public void showProducts() {
        productService.getProducts().forEach(System.out::println);
    }

    public void addToCart(long productId, int quantity) {
        Product product = productService.reserveStock(productId, quantity);
        System.out.printf("Đã thêm %d '%s' vào giỏ. Tồn kho còn: %d%n",
                quantity, product.getName(), product.getStockQuantity());
    }
}
