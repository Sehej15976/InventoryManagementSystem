package com.inventory.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;


import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedNativeQueries;
import javax.persistence.NamedNativeQuery;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.Table;

import javax.persistence.SqlResultSetMappings;
import javax.persistence.Column;
import javax.persistence.ColumnResult;


/**
 * Product Entity
 * Demonstrates @NamedQuery and @NamedNativeQuery annotations.
 *
 * Named Query Types used here:
 *   1. @NamedQuery        – JPQL (database-portable)
 *   2. @NamedNativeQuery  – Raw SQL (database-specific)
 */
@Entity
@Table(name="products")
@NamedQueries({
	 /* ---------- Basic Queries ---------- */
	@NamedQuery(
			name = "Product.findAll",
			query= "SELECT p FROM Product p"
	),
	@NamedQuery(
	        name  = "Product.findById",
	        query = "SELECT p FROM Product p WHERE p.id = :id"
	),
	/*Filter by field*/
	@NamedQuery(
			name  = "Product.findByName",
	        query = "SELECT p FROM Product p WHERE p.name = :name"
	),
	@NamedQuery(
			name  = "Product.findByCategory",
	        query = "SELECT p FROM Product p WHERE p.category.name = :categoryName"
	),

    /* ---------- Price Range ---------- */
	@NamedQuery(
			name  = "Product.findByPriceRange",
	        query = "SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice ORDER BY p.price ASC"
	),
	 @NamedQuery(
		    name  = "Product.findUnderPrice",
		    query = "SELECT p FROM Product p WHERE p.price < :maxPrice ORDER BY p.price ASC"
	),
	/* ---------- Stock / Inventory ---------- */
	 @NamedQuery(
			name = "Product.findLowStock",
			query = "SELECT p FROM Product p WHERE p.stockQuantity <= :threshold ORDER BY p.stockQuantity ASC "
	),
	 @NamedQuery(
			name = "Product.findOutOfStock",
			query = "SELECT p FROM Product p WHERE p.stockQuantity = 0"

	),
	 @NamedQuery(
			name = "Product.findInStock",
			query = "SELECT p FROM Product p WHERE p.stockQuantity > 0"

	),
	 
	/*Search*/
	 @NamedQuery(
			name  = "Product.searchByName",
		    query = "SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))"
	 ), 
	 /* ---------- Aggregate ---------- */
	 @NamedQuery(
			 name = "Product.countByCategory",
			 query = "SELECT COUNT(p) FROM Product p WHERE p.category.name = :categoryName"

	),
	 @NamedQuery(
			 name = "Product.averagePriceByCategory",
			 query ="SELECT AVG(p.price) FROM Product p WHERE p.category.name = :categoryName"

	),
	@NamedQuery(
			 name = "Product.totalInventoryValue",
			 query = "SELECT SUM(p.price * p.stockQuantity) FROM Product p "

	),
	 
	 /* ---------- Update / Delete ---------- */
	@NamedQuery(
	        name  = "Product.updateStock",
	        query = "UPDATE Product p SET p.stockQuantity = :quantity WHERE p.id = :id"
     ),
	@NamedQuery(
		    name  = "Product.deleteByCategory",
		    query = "DELETE FROM Product p WHERE p.category.name = :categoryName"
	)	
})

//─── Native SQL Named Queries 
	@NamedNativeQueries({
		@NamedNativeQuery(
				name = "Product.findTopExpensive",
				query = "SELECT * FROM products ORDER BY price DESC LIMIT :limit",
				resultClass = Product.class
		),
		@NamedNativeQuery(
			    name             = "Product.inventorySummary",
			    query            = "SELECT c.name AS category, " +
			                       "COUNT(p.id) AS total_products, " +
			                       "SUM(p.stock_quantity) AS total_stock, " +
			                       "ROUND(SUM(p.price * p.stock_quantity), 2) AS inventory_value " +
			                       "FROM products p " +
			                       "JOIN categories c ON p.category_id = c.id " +
			                       "GROUP BY c.name " +
			                       "ORDER BY inventory_value DESC",
			    resultSetMapping = "InventorySummaryMapping"
	 )
	})
//
//
////─── SqlResultSetMapping for native query 
@SqlResultSetMappings({
    @SqlResultSetMapping(
        name    = "InventorySummaryMapping",
        columns = {
            @ColumnResult(name = "category"),
            @ColumnResult(name = "total_products", type = Long.class),
            @ColumnResult(name = "total_stock",    type = Long.class),
            @ColumnResult(name = "inventory_value", type = java.math.BigDecimal.class)
        }
    )
})



//-JPQL Named Queries
public class Product {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "name", nullable = false, length = 150)
	private String name;
	
	@Column(name = "description", length = 500)	
	private String description;
	
	@Column(name = "price", nullable = false, precision = 10, scale = 2)
	private BigDecimal price;
	
	@Column(name = "stock_quantity", nullable = false)
	private int stockQuantity;
	
	@Column(name = "sku", unique = true, length = 50)
	private String sku;  // Stock Keeping Unit
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;
	
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	@PrePersist
	public void onCreate() {
		createdAt = LocalDateTime.now();
	}
	
	@PreUpdate
	public void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	// Add this — JPA needs it
	public Product() {}
	 // ── Constructors 
	public Product( String name, String description, BigDecimal price, int stockQuantity, String sku,
			Category category) {
		
		
		this.name = name;
		this.description = description;
		this.price = price;
		this.stockQuantity = stockQuantity;
		this.sku = sku;
		this.category = category;
		
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public int getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(int stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	
	@Override
	public String toString() {
	    return "Product [id=" + id + 
	           ", name=" + name + 
	           ", price=" + price + 
	           ", stockQuantity=" + stockQuantity + 
	           ", sku=" + sku + "]";
	}
	
	
	
	
}
