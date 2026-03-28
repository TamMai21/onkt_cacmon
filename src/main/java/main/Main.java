package main;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;

import dao.OrderDAO;
import entity.Product;
import entity.Supplier;

import java.util.List;

public class Main {
    private static final String URI = "neo4j://127.0.0.1:7687";
    private static final String USER = "neo4j";
    private static final String PASSWORD = "12345678";

    public static void main(String[] args) {
        try (Driver driver = GraphDatabase.driver(URI, AuthTokens.basic(USER, PASSWORD))) {
            OrderDAO dao = new OrderDAO(driver);

            System.out.println("=== TEST ORDERDAO ===\n");

            // a) Test Range Index và listProductsBySupplier
            System.out.println("--- Test a) Range Index và List Products By Supplier ---");
            dao.createRangeIndexOnSupplierCompanyName();

            String testCompanyName = "Pavlova Ltd.";
            System.out.println("\nLấy sản phẩm của công ty '" + testCompanyName + "' (Trang 1, Kích thước 5):");
            List<Product> products = dao.listProductsBySupplier(testCompanyName, 1, 5);
            if (products.isEmpty()) {
                System.out.println(" -> Không tìm thấy sản phẩm nào.");
            } else {
                products.forEach(
                        p -> System.out.println(" - ID: " + p.getProductID() + " | Tên: " + p.getProductName() +
                                " | Giá: " + p.getUnitPrice() + " | Kho: " + p.getUnitsInStock()));
            }

            // Test phân trang
            System.out.println("\nTest Phân trang - Trang 2, Kích thước 3:");
            List<Product> productsPage2 = dao.listProductsBySupplier(testCompanyName, 2, 3);
            productsPage2
                    .forEach(p -> System.out.println(" - ID: " + p.getProductID() + " | Tên: " + p.getProductName()));

            // Test validate input
            System.out.println("\nTest Validate Input - companyName rỗng:");
            List<Product> emptyList = dao.listProductsBySupplier("", 1, 5);
            System.out.println(" -> Kết quả: " + (emptyList.isEmpty() ? "Trả về danh sách rỗng ✓" : "Có lỗi"));

            System.out.println("\nTest Validate Input - page < 1:");
            List<Product> invalidPage = dao.listProductsBySupplier(testCompanyName, 0, 5);
            System.out.println(" -> Kết quả: " + (invalidPage.isEmpty() ? "Trả về danh sách rỗng ✓" : "Có lỗi"));

            // b) Test updateSupplier
            System.out.println("\n--- Test b) Update Supplier ---");
            String testSupplierID = "S006";
            System.out.println("Cập nhật Nhà cung cấp có ID: " + testSupplierID);
            Supplier supplierToUpdate = new Supplier();
            supplierToUpdate.setSuppierID(testSupplierID);
            supplierToUpdate.setCompanyName("Công ty Đã Cập Nhật");
            supplierToUpdate.setContactName("Người Liên Hệ Mới");
            supplierToUpdate.setCountry("Vietnam");

            boolean isUpdated = dao.updateSupplier(supplierToUpdate);
            System.out.println(" -> Kết quả: " + (isUpdated ? "Thành công ✓" : "Thất bại"));

            // Test validate
            System.out.println("\nTest Validate - supplier null:");
            boolean nullResult = dao.updateSupplier(null);
            System.out.println(" -> Kết quả: " + (nullResult ? "Lỗi" : "Trả về false ✓"));

            System.out.println("\nTest Validate - SupplierID rỗng:");
            Supplier invalidSupplier = new Supplier();
            invalidSupplier.setSuppierID("");
            invalidSupplier.setCompanyName("Test");
            boolean emptyIDResult = dao.updateSupplier(invalidSupplier);
            System.out.println(" -> Kết quả: " + (emptyIDResult ? "Lỗi" : "Trả về false ✓"));

            // c) Test calculateTotalOrder
            System.out.println("\n--- Test c) Calculate Total Order ---");
            String testOrderID = "O001";
            System.out.println("Tính tổng tiền đơn hàng có ID: " + testOrderID);
            double total = dao.calculateTotalOrder(testOrderID);
            System.out.println(" -> Tổng tiền: " + total);

            // Test các order ID khác
            System.out.println("\nTính tổng tiền đơn hàng có ID: O002");
            double total2 = dao.calculateTotalOrder("O002");
            System.out.println(" -> Tổng tiền: " + total2);

            // Test validate
            System.out.println("\nTest Validate - orderID null:");
            double nullOrderTotal = dao.calculateTotalOrder(null);
            System.out.println(" -> Kết quả: " + (nullOrderTotal == 0.0 ? "Trả về 0.0 ✓" : "Có lỗi"));

            System.out.println("\nTest Validate - orderID rỗng:");
            double emptyOrderTotal = dao.calculateTotalOrder("");
            System.out.println(" -> Kết quả: " + (emptyOrderTotal == 0.0 ? "Trả về 0.0 ✓" : "Có lỗi"));

            System.out.println("\n=== KẾT THÚC TEST ===");

        } catch (Exception e) {
            System.err.println("Lỗi hệ thống: " + e.getMessage());
            e.printStackTrace();
        }
    }
}