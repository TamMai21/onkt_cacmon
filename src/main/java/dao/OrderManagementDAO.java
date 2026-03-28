package dao;

import org.neo4j.driver.*;

import model.Product;
import model.Supplier;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderManagementDAO {
    private final Driver driver;

    public OrderManagementDAO(Driver driver) {
        this.driver = driver;
    }

    public void createRangeIndexSupplier() {
        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            session.run("CREATE RANGE INDEX supplier_company_name IF NOT EXISTS FOR (s:Supplier) ON (s.companyName)");
            System.out.println("Range Index created on Supplier.companyName");
        } catch (Exception e) {
            System.err.println("Error creating Range Index: " + e.getMessage());
        }
    }

    public List<Product> listProductsBySupplier(String companyName, int page, int size) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("CompanyName không được null hoặc rỗng");
        }
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("Page và Size phải là số nguyên dương (>= 1)");
        }
        int skip = (page - 1) * size;
        String cypher = "MATCH (s:Supplier {company_name: $companyName})-[:SUPPLIES]->(p:Product) "
                .concat("RETURN toString(p.product_id) AS id, p.product_name AS name, p.unit AS unit, ")
                .concat("toFloat(p.unit_price) AS price, toInteger(p.units_in_stock) AS stock ")
                .concat("ORDER BY p.product_name SKIP $skip LIMIT $limit");
        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters(
                    "companyName", companyName,
                    "skip", skip,
                    "limit", size));

            // Sử dụng stream() để xử lý kết quả
            return result.stream()
                    .map(record -> Product.builder()
                            .productID(record.get("id").asString())
                            .productName(record.get("name").asString())
                            .unit(record.get("unit").asString())
                            .unitPrice(record.get("price").asDouble())
                            .unitsInStock(record.get("stock").asInt())
                            .build())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error fetching products: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean updateSupplier(Supplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("Supplier không được null");
        }
        if (supplier.getSupplierID() == null || supplier.getSupplierID().trim().isEmpty()) {
            throw new IllegalArgumentException("SupplierID không được null hoặc rỗng");
        }
        if (supplier.getCompanyName() == null || supplier.getCompanyName().trim().isEmpty()) {
            throw new IllegalArgumentException("CompanyName không được null hoặc rỗng");
        }
        String cypher = "MATCH (s:Supplier {supplier_id: $id}) "
                .concat("SET s.company_name = $name ")
                .concat("RETURN count(s) AS updatedCount");
        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters(
                    "id", supplier.getSupplierID(),
                    "name", supplier.getCompanyName()));
            return result.single().get("updatedCount").asInt() > 0;
        } catch (Exception e) {
            System.err.println("Error updating supplier: " + e.getMessage());
            return false;
        }
    }

    public double calculateTotalOrder(String orderID) {
        if (orderID == null || orderID.trim().isEmpty()) {
            return 0.0;
        }
        String cypher = "MATCH (o:Order {order_id: $id})-[r:ORDERS]->(p:Product) "
                .concat("RETURN sum(toFloat(r.quantity) * toFloat(r.unit_price) * (1 - toFloat(r.discount))) AS total");
        try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
            Result result = session.run(cypher, Values.parameters("id", orderID));
            if (result.hasNext()) {
                return result.single().get("total").asDouble(0.0);
            }
        } catch (Exception e) {
            System.err.println("Error calculating total order: " + e.getMessage());
        }

        return 0.0;
    }
}