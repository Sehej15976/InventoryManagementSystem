package com.inventory.main;

import java.math.BigDecimal;

import com.inventory.service.ProductService;
import com.inventory.util.JPAUtil;

public class Main {

    public static void main(String[] args) {

        ProductService service = new ProductService();

        try {
            // Insert data
            System.out.println("\n" + "=".repeat(60));
            System.out.println("  SEEDING CATEGORIES AND PRODUCTS");
            System.out.println("=".repeat(60));

            service.createCategory("Electronics", "Electronic gadgets and devices");
            service.createCategory("Clothing", "Apparel and accessories");
            service.createCategory("Groceries", "Food and beverages");

            service.addProduct("Laptop Pro 15", "High-perf laptop", new BigDecimal("89999.00"), 15, "ELEC-001", "Electronics");
            service.addProduct("Wireless Mouse", "Ergonomic mouse", new BigDecimal("1499.00"), 0, "ELEC-002", "Electronics");
            service.addProduct("USB-C Hub", "7-in-1 hub", new BigDecimal("2999.00"), 50, "ELEC-003", "Electronics");
            service.addProduct("Noise Cancelling Headphones", "Over-ear ANC", new BigDecimal("12999.00"), 8, "ELEC-004", "Electronics");
            service.addProduct("Cotton T-Shirt", "100% cotton tee", new BigDecimal("499.00"), 200, "CLTH-001", "Clothing");
            service.addProduct("Denim Jeans", "Slim fit jeans", new BigDecimal("1999.00"), 3, "CLTH-002", "Clothing");
            service.addProduct("Running Shoes", "Lightweight shoes", new BigDecimal("3499.00"), 12, "CLTH-003", "Clothing");
            service.addProduct("Organic Oats", "1kg rolled oats", new BigDecimal("199.00"), 500, "GROC-001", "Groceries");
            service.addProduct("Almonds 500g", "Premium almonds", new BigDecimal("699.00"), 2, "GROC-002", "Groceries");
            service.addProduct("Green Tea 100pk", "Herbal green tea", new BigDecimal("349.00"), 0, "GROC-003", "Groceries");

            // 2. Find All
            section("Product.findAll - All Products");
            service.getAllProducts().forEach(System.out::println);

            // 3. Find By Category
            section("Product.findByCategory - Electronics");
            service.getProductsByCategory("Electronics").forEach(System.out::println);

            // 4. Price Range
            section("Product.findByPriceRange - Rs.500 to Rs.5000");
            service.getProductsByPriceRange(new BigDecimal("500"), new BigDecimal("5000"))
                    .forEach(System.out::println);

            // 5. Search
            section("Product.searchByName - keyword 'shoe'");
            service.searchProducts("shoe").forEach(System.out::println);

            // 6. Low Stock
            section("Product.findLowStock - stock <= 5");
            service.getLowStockProducts(5).forEach(p ->
                    System.out.printf("  %-30s  stock=%d%n", p.getName(), p.getStockQuantity()));

            // 7. Out of Stock
            section("Product.findOutOfStock");
            service.getOutOfStockProducts().forEach(p ->
                    System.out.println("  OUT OF STOCK: " + p.getName()));

            // 8. Bulk UPDATE
            section("Product.updateStock - Restock Wireless Mouse (id=12)");
            service.restockProduct(12L, 30);
            service.getProduct(12L).ifPresent(p ->
                    System.out.println("  After restock: " + p));

            // 9. Native SQL — Inventory Summary
            service.printInventorySummary();

        } finally {
            JPAUtil.shutdown();
        }
    }

    private static void section(String title) {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("  " + title);
        System.out.println("-".repeat(60));
    }
}


