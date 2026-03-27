# JPA Product Inventory — Named Queries Demo

A beginner-friendly Maven project demonstrating **JPA Named Queries** using **Hibernate 5** and **MySQL**.  
Built with `javax.persistence` (JPA 2.2).

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technologies Used](#technologies-used)
3. [Project Structure](#project-structure)
4. [Setup Instructions](#setup-instructions)
5. [How to Run](#how-to-run)
6. [Named Queries Reference](#named-queries-reference)
7. [Common Errors & Fixes](#common-errors--fixes)
8. [Key Concepts](#key-concepts)

---

## 📌 Project Overview

This project manages a **Product Inventory System** with two entities:

- **Category** — Electronics, Clothing, Groceries
- **Product** — Items with name, price, stock, SKU, and category

It demonstrates how to define and use **JPA Named Queries** to perform all types of database operations — select, filter, search, aggregate, update, and delete — without writing raw SQL in your Java code.

---

## Technologies Used

| Technology | Version | Purpose |
|---|---|---|
| Java | 11 | Programming language |
| Maven | 3.x | Build tool |
| Hibernate | 5.6.15.Final | JPA implementation |
| javax.persistence | 2.2 | JPA API |
| MySQL | 8.x | Database |
| MySQL Connector/J | 8.0.33 | JDBC driver |

---

## Project Structure

```
jpa-product-inventory/
│
├── pom.xml                          → Maven dependencies & build config
├── setup.sql                        → MySQL database & table creation script
├── README.md                        → This file
│
└── src/
    └── main/
        ├── java/
        │   └── com/inventory/
        │       │
        │       ├── Main.java                  → Entry point, runs all demos
        │       │
        │       ├── entity/
        │       │   ├── Product.java           → Product entity + all @NamedQuery
        │       │   └── Category.java          → Category entity + @NamedQuery
        │       │
        │       ├── dao/
        │       │   ├── ProductDAO.java        → DB operations using named queries
        │       │   └── CategoryDAO.java       → DB operations for Category
        │       │
        │       ├── service/
        │       │   └── ProductService.java    → Business logic layer
        │       │
        │       └── util/
        │           └── JPAUtil.java           → EntityManagerFactory singleton
        │
        └── resources/
            └── META-INF/
                └── persistence.xml            → JPA + MySQL configuration
```

---

## Setup Instructions

### Step 1 — Install Requirements

Make sure you have the following installed:
- Java JDK 11+
- Maven 3.x
- MySQL 8.x

### Step 2 — Create the Database

Open MySQL command prompt and run:

```sql
CREATE DATABASE inventory_db;
```

That is all you need to do manually.  
Hibernate will **auto-create the tables** when you run the project.

### Step 3 — Configure Database Credentials

Open `src/main/resources/META-INF/persistence.xml` and update your MySQL password:

```xml
<property name="javax.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/inventory_db?useSSL=false&amp;serverTimezone=UTC&amp;allowPublicKeyRetrieval=true"/>
<property name="javax.persistence.jdbc.user"     value="root"/>
<property name="javax.persistence.jdbc.password" value="your_password_here"/>
```

---

## How to Run

Open terminal in the project root folder and run:

```bash
mvn clean compile exec:java
```

### What happens when you run it:

1. Hibernate connects to MySQL
2. Tables `categories` and `products` are auto-created
3. Sample data is inserted (3 categories, 10 products)
4. All Named Queries are executed and results are printed

### Expected Console Output:

```
============================================================
  SEEDING CATEGORIES AND PRODUCTS
============================================================
✅ Saved: Category{id=1, name='Electronics'}
✅ Saved: Category{id=2, name='Clothing'}
...

────────────────────────────────────────────────────────────
  🔍 Product.findAll — All Products
────────────────────────────────────────────────────────────
Product [id=1, name=Laptop Pro 15, price=89999.00, ...]
Product [id=2, name=Wireless Mouse, price=1499.00, ...]
...

📊 Inventory Summary (Native SQL):
  Category        Products  Total Stock    Inventory Value
  ------------------------------------------------------------
  Electronics            4           73        ₹1424985.00
  ...
```

### To verify data in MySQL after running:

```sql
USE inventory_db;
SELECT * FROM categories;
SELECT * FROM products;
```

### Running multiple times:

If you run the project more than once, it will try to insert duplicate data.  
Before running again, clear the tables:

```sql
USE inventory_db;
DELETE FROM products;
DELETE FROM categories;
ALTER TABLE products AUTO_INCREMENT = 1;
ALTER TABLE categories AUTO_INCREMENT = 1;
```

---

##📚 Named Queries Reference

### JPQL Named Queries on `Product.java`

| Query Name | Type | Description |
|---|---|---|
| `Product.findAll` | SELECT | Fetch all products |
| `Product.findById` | SELECT | Fetch product by ID |
| `Product.findByName` | SELECT | Exact name match |
| `Product.findByCategory` | SELECT | All products in a category |
| `Product.findByPriceRange` | SELECT | Products between min and max price |
| `Product.findUnderPrice` | SELECT | Products below a price |
| `Product.findLowStock` | SELECT | Stock at or below threshold |
| `Product.findOutOfStock` | SELECT | Stock = 0 |
| `Product.findInStock` | SELECT | Stock > 0 |
| `Product.searchByName` | SELECT | LIKE keyword search |
| `Product.countByCategory` | AGGREGATE | COUNT products in category |
| `Product.averagePriceByCategory` | AGGREGATE | AVG price in category |
| `Product.totalInventoryValue` | AGGREGATE | SUM of price × stock |
| `Product.updateStock` | UPDATE | Bulk update stock quantity |
| `Product.deleteByCategory` | DELETE | Bulk delete by category |

### JPQL Named Queries on `Category.java`

| Query Name | Description |
|---|---|
| `Category.findAll` | All categories sorted by name |
| `Category.findByName` | Find category by exact name |
| `Category.countProducts` | Product count per category |

### Native SQL Named Queries on `Product.java`

| Query Name | Description |
|---|---|
| `Product.findTopExpensive` | Top N most expensive (uses SQL LIMIT) |
| `Product.inventorySummary` | Full inventory report grouped by category |

---

## Common Errors & Fixes

| Error | Cause | Fix |
|---|---|---|
| `No identifier specified for entity` | `@Id` missing or wrong import | Make sure `import javax.persistence.*` is used and `@Id` is above the `id` field |
| `could not resolve property: stockQuantity` | Field named `StockQuantity` (capital S) | Rename to `stockQuantity` (lowercase s) |
| `Duplicate entry` | Running project twice inserts duplicate data | Clear tables with DELETE before running again |
| `LazyInitializationException` | Accessing `category` after session closed | Change `FetchType.LAZY` to `FetchType.EAGER` in `Product.java` |
| `A named query must have a name` | Java text block `"""..."""` used on Java 11 | Replace with regular String concatenation `"..." + "..."` |
| `You can only annotate one callback method with @PrePersist` | Two `@PrePersist` methods in entity | Keep only one `@PrePersist` method |

---

## 🧠 Key Concepts

### What is a Named Query?

A Named Query is a JPQL or SQL query that is **defined once on the entity class** using annotations and **called by name** anywhere in the code.

```java
// 1. Define on Entity (Product.java)
@NamedQuery(
    name  = "Product.findByCategory",
    query = "SELECT p FROM Product p WHERE p.category.name = :categoryName"
)

// 2. Use in DAO (ProductDAO.java) — call by name
TypedQuery<Product> query = em.createNamedQuery("Product.findByCategory", Product.class);
query.setParameter("categoryName", "Electronics");
List<Product> products = query.getResultList();
```

### Why Named Queries over regular queries?

| Feature | Named Query | Inline Query |
|---|---|---|
| Defined at | Startup (on Entity) | Runtime (inside method) |
| Validated at | App startup | First execution |
| Pre-compiled | ✅ Yes | ❌ No |
| Reusable | ✅ Yes — called by name | ❌ Must rewrite each time |
| SQL Injection risk | ✅ None — always parameterized | ⚠️ Risk if string concatenated |

### Architecture — 3 Layers

```
Main.java
    ↓  calls
ProductService.java   →  Business Logic (validates, coordinates)
    ↓  calls
ProductDAO.java       →  Data Access (runs Named Queries)
    ↓  uses
Product.java          →  Entity (holds @NamedQuery definitions)
    ↓  maps to
MySQL Database        →  products table
```

### JPQL vs SQL

| | JPQL | Native SQL |
|---|---|---|
| Works on | Java entity fields | Database column names |
| Example | `p.stockQuantity` | `p.stock_quantity` |
| Annotation | `@NamedQuery` | `@NamedNativeQuery` |
| Portable | ✅ Any database | ❌ Database-specific |

---


## ⭐ Features

1. Product & Category management
2. Search by keyword
3. Filter by price range
4. Low stock detection
5. Out of stock detection
6. Inventory summary report
7. Bulk update operations


## 👨‍💻 Authors
Sehej Chitale


## ⭐Usage/Examples

```
Use this project for:

1. Learning JPA & Hibernate
2. Interview preparation
3. Backend project demonstration
```






