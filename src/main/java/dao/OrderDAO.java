package dao;

import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.*;
import entity.Product;
import entity.Supplier;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.rmi.server.LogStream.log;

@Slf4j
public class OrderDAO {
    private final Driver driver;

    public OrderDAO(Driver driver) {
        this.driver = driver;
    }

    // a
    public void createRangeIndexOnSupplierCompanyName() {
        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            session.run(
                    "CREATE RANGE INDEX idx_supplier_company_name IF NOT EXISTS FOR (s:Supplier) ON (s.companyName)");
            System.out.println("✓ Range Index created on Supplier.companyName");
        } catch (Exception e) {
            System.err.println("✗ Error creating Range Index: " + e.getMessage());
        }
    }

    // a
    public List<Product> listProductsBySupplier(String companyName, int page, int size) {
        if (companyName == null || companyName.trim().isEmpty()) {
            log.info("Company name is empty");
            return List.of();
        }
        if (page < 1) {
            log.info("Page number must be greater than 0");
            return List.of();
        }
        if (size < 1) {
            log.info("Page size must be greater than 0");
            return List.of();
        }

        int skip = (page - 1) * size;
        String cypher = "MATCH (s:Supplier {companyName: $companyName})-[:SUPPLIES]->(p:Product) "
                .concat("RETURN p.productID as productID, p.productName as productName, p.unit as unit, ")
                .concat("p.unitPrice as unitPrice, p.unitsInStock as unitsInStock ")
                .concat("ORDER BY p.productName ASC ")
                .concat("SKIP $skip LIMIT $limit");

        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters(
                    "companyName", companyName,
                    "skip", skip,
                    "limit", size));

            return result.stream()
                    .map(record -> Product.builder()
                            .productID(record.get("productID").asString())
                            .productName(record.get("productName").asString())
                            .unit(record.get("unit").asString())
                            .unitPrice(record.get("unitPrice").asDouble())
                            .unitsInStock(record.get("unitsInStock").asInt())
                            .supplier(Supplier.builder().companyName(companyName).build())
                            .build())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.info("✗ Error fetching products: " + e.getMessage());
            return List.of();
        }
    }

    // b
    public boolean updateSupplier(Supplier supplier) {
        if (supplier == null) {
            log.info("Supplier is not null");
            return false;
        }
        if (supplier.getSuppierID() == null || supplier.getSuppierID().trim().isEmpty()) {
            log.info("SupplierID is empty");
            return false;
        }
        if (supplier.getCompanyName() == null || supplier.getCompanyName().trim().isEmpty()) {
            log.info("CompanyName is empty");
            return false;
        }

        String cypher = "MATCH (s:Supplier {suppierID: $suppierID}) "
                .concat("SET s.companyName = $companyName, ")
                .concat("s.contactName = $contactName, ")
                .concat("s.country = $country ")
                .concat("RETURN count(s) AS updatedCount");

        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters(
                    "suppierID", supplier.getSuppierID(),
                    "companyName", supplier.getCompanyName(),
                    "contactName", supplier.getContactName(),
                    "country", supplier.getCountry()));

            int updatedCount = result.single().get("updatedCount").asInt();
            if (updatedCount > 0) {
                System.out.println("✓ Supplier updated successfully");
                return true;
            } else {
                System.out.println("✗ Supplier with ID " + supplier.getSuppierID() + " does not exist");
                return false;
            }
        } catch (Exception e) {
            System.err.println("✗ Error updating supplier: " + e.getMessage());
            return false;
        }
    }

    // c
    public double calculateTotalOrder(String orderID) {
        if (orderID == null || orderID.trim().isEmpty()) {
            System.out.println("✗ OrderID is null or empty, returning 0");
            return 0.0;
        }

        // Query Cypher: Tìm đơn hàng và tính tổng tiền dựa trên công thức
        String cypher = "MATCH (o:Order {orderId: $orderId})-[od:CONTAINS]->(p:Product) " +
                "RETURN sum(od.quantity * od.unitPrice * (1 - od.discount)) AS total";

        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters("orderId", orderID));

            if (result.hasNext()) {
                Value totalValue = result.single().get("total");
                if (!totalValue.isNull()) {
                    double total = totalValue.asDouble();
                    System.out.println("✓ Total for order " + orderID + ": " + total);
                    return total;
                }
            }

            // Nếu không tồn tại hoặc không có chi tiết đơn hàng
            System.out.println("✗ Order with ID " + orderID + " does not exist or has no details");
            return 0.0;
        } catch (Exception e) {
            System.err.println("✗ Error calculating total order: " + e.getMessage());
            return 0.0;
        }
    }
}
