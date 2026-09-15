import controller.ProductController;
import data.DBConnection;
import data.ProductRepositoryImpl;
import data.ProductRepository;
import di.ServiceCollection;
import di.ServiceLifetime;
import di.ServiceProvider;
import service.ProductService;
import service.ProductServiceImpl;

import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ServiceCollection services = new ServiceCollection()
                .add(DBConnection.class, ServiceLifetime.SCOPED, provider -> new DBConnection())
                .add(ProductRepository.class, ServiceLifetime.SCOPED,
                        provider -> new ProductRepositoryImpl(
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
            runMenu(controller, new Scanner(System.in));
        }
    }

    private static void runMenu(ProductController controller, Scanner scanner) {
        while (true) {
            System.out.println("\n=== QUẢN LÝ SẢN PHẨM TRÁI CÂY ===");
            System.out.println("1. Hiển thị danh sách sản phẩm");
            System.out.println("2. Thêm sản phẩm vào giỏ");
            System.out.println("0. Dừng chương trình");
            System.out.print("Vui lòng chọn: ");

            if (!scanner.hasNextLine()) {
                System.out.println("\nĐã dừng chương trình.");
                return;
            }

            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    System.out.println("\n--- DANH SÁCH SẢN PHẨM ---");
                    controller.showProducts();
                }
                case 2 -> addProductToCart(controller, scanner);
                case 0 -> {
                    System.out.println("Đã dừng chương trình.");
                    return;
                }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private static void addProductToCart(ProductController controller, Scanner scanner) {
        System.out.print("Nhập mã sản phẩm: ");
        if (!scanner.hasNextLine()) return;
        String productIdInput = scanner.nextLine().trim();

        System.out.print("Nhập số lượng: ");
        if (!scanner.hasNextLine()) return;
        String quantityInput = scanner.nextLine().trim();

        try {
            long productId = Long.parseLong(productIdInput);
            int quantity = Integer.parseInt(quantityInput);
            controller.addToCart(productId, quantity);
        } catch (NumberFormatException exception) {
            System.out.println("Vui lòng nhập số.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Không thể thêm: " + exception.getMessage());
        }
    }
}
