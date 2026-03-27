package com.inventory.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.inventory.dao.CategoryDAO;
import com.inventory.dao.ProductDAO;
import com.inventory.entity.Category;
import com.inventory.entity.Product;

//ProductService — Business logic layer.
//Calls DAO methods (which in turn use Named Queries).

public class ProductService {
	private final ProductDAO productDAO = new ProductDAO();
	private final CategoryDAO categoryDAO = new CategoryDAO();

	//Category Operations 
	public Category createCategory(String name, String description) {
        return categoryDAO.save(new Category(name, description));
    }

    public Optional<Category> getCategoryByName(String name) {
        return categoryDAO.findByName(name);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }
    
    //Product operations
    public Product addProduct(String name, String description,
            BigDecimal price, int stock, String sku,
            String categoryName) {
Category category = categoryDAO.findByName(categoryName)
.orElseThrow(() -> new RuntimeException("Category not found: " + categoryName));
return productDAO.save(new Product(name, description, price, stock, sku, category));
}

    public Optional<Product> getProduct(Long id) {
        return productDAO.findById(id);
    }
    
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }
    
    //Named Query Operations 
    public List<Product> getProductsByCategory(String categoryName) {
        return productDAO.findByCategory(categoryName);
    }

    public List<Product> getProductsByPriceRange(BigDecimal min, BigDecimal max) {
        return productDAO.findByPriceRange(min, max);
    }

    public List<Product> searchProducts(String keyword) {
        return productDAO.searchByName(keyword);
    }

    public List<Product> getLowStockProducts(int threshold) {
        return productDAO.findLowStock(threshold);
    }

    public List<Product> getOutOfStockProducts() {
        return productDAO.findOutOfStock();
    }

    public void restockProduct(Long productId, int newQuantity) {
        int updated = productDAO.updateStock(productId, newQuantity);
        System.out.println("Updated " + updated + " product(s).");
    }

    
    public void printInventorySummary() {
        System.out.println("\nInventory Summary (Native SQL):");
        System.out.printf("  %-15s %10s %12s %18s%n", "Category", "Products", "Total Stock", "Inventory Value");
        System.out.println("  " + "-".repeat(60));
        List<Object[]> rows = productDAO.getInventorySummary();
        for (Object[] row : rows) {
            System.out.printf("  %-15s %10s %12s %18s%n",
                    row[0], row[1], row[2],
                    String.format("%.2f", ((java.math.BigDecimal) row[3])));
        }
    }



    

}
