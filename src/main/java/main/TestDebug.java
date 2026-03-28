package main;

import org.neo4j.driver.*;

public class TestDebug {
    private static final String URI = "neo4j://127.0.0.1:7687";
    private static final String USER = "neo4j";
    private static final String PASSWORD = "12345678";

    public static void main(String[] args) {
        try (Driver driver = GraphDatabase.driver(URI, AuthTokens.basic(USER, PASSWORD))) {
            try (Session session = driver.session(SessionConfig.forDatabase("tam"))) {
                
                // Test 1: List all suppliers
                System.out.println("=== Test 1: List all Suppliers ===");
                Result result1 = session.run("MATCH (s:Supplier) RETURN s.suppierID, s.companyName LIMIT 10");
                result1.forEachRemaining(r -> System.out.println("ID: " + r.get("s.suppierID") + " | Name: " + r.get("s.companyName")));
                
                // Test 2: List all orders
                System.out.println("\n=== Test 2: List all Orders ===");
                Result result2 = session.run("MATCH (o:Order) RETURN o.orderId LIMIT 10");
                result2.forEachRemaining(r -> System.out.println("OrderID: " + r.get("o.orderId")));
                
                // Test 3: Check Order-Product relationship
                System.out.println("\n=== Test 3: Check Order O001 structure ===");
                Result result3 = session.run("MATCH (o:Order {orderId: 'O001'})-[r:CONTAINS]->(p:Product) RETURN o, r, p LIMIT 3");
                if (result3.hasNext()) {
                    result3.forEachRemaining(r -> {
                        System.out.println("Order: " + r.get("o").asNode().asMap());
                        System.out.println("Relationship: " + r.get("r").asRelationship().asMap());
                        System.out.println("Product: " + r.get("p").asNode().asMap());
                        System.out.println("---");
                    });
                } else {
                    System.out.println("No data for O001");
                }
                
                // Test 4: Check total calculation
                System.out.println("\n=== Test 4: Calculate total for O001 ===");
                Result result4 = session.run(
                    "MATCH (o:Order {orderId: 'O001'})-[od:CONTAINS]->(p:Product) " +
                    "RETURN sum(od.quantity * od.unitPrice * (1 - od.discount)) AS total"
                );
                if (result4.hasNext()) {
                    System.out.println("Total: " + result4.next().get("total"));
                } else {
                    System.out.println("No result");
                }
                
                // Test 5: Check what's in database
                System.out.println("\n=== Test 5: First Supplier details ===");
                Result result5 = session.run("MATCH (s:Supplier) RETURN s LIMIT 1");
                if (result5.hasNext()) {
                    System.out.println(result5.next().get("s").asNode().asMap());
                }
                
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
