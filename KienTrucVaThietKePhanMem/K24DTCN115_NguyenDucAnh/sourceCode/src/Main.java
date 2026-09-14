import controller.ProductController;
import data.DBConnection;
import data.InMemoryProductRepository;
import data.ProductRepository;
import di.ServiceCollection;
import di.ServiceLifetime;
import di.ServiceProvider;
import service.ProductService;
import service.ProductServiceImpl;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ServiceCollection services = new ServiceCollection()
                .add(DBConnection.class, ServiceLifetime.SCOPED, provider -> new DBConnection())
                .add(ProductRepository.class, ServiceLifetime.SCOPED,
                        provider -> new InMemoryProductRepository(
                                provider.getRequiredService(DBConnection.class)))
                .add(ProductService.class, ServiceLifetime.TRANSIENT,
                        provider -> new ProductServiceImpl(
                                provider.getRequiredService(ProductRepository.class)))
                .add(ProductController.class, ServiceLifetime.TRANSIENT,
                        provider -> new ProductController(
                                provider.getRequiredService(ProductService.class)));

        try (ServiceProvider root = services.buildServiceProvider();
             ServiceProvider scope = root.createScope()) {
            ProductController controller = scope.getRequiredService(ProductController.class);

            System.out.println("=== QUẢN LÝ SẢN PHẨM TRÁI CÂY ===");
            controller.showProducts();

            System.out.println("\n=== THÊM SẢN PHẨM VÀO GIỎ ===");
            controller.addToCart(1, 3);

            System.out.println("\n=== KIỂM TRA TỒN KHO ===");
            try {
                controller.addToCart(3, 20);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Từ chối: " + exception.getMessage());
            }

            System.out.println("\n=== DANH SÁCH SAU KHI CẬP NHẬT ===");
            controller.showProducts();
        }
    }
}
