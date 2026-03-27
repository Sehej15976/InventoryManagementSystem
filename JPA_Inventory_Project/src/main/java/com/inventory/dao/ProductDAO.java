package com.inventory.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;

import com.inventory.entity.Product;
import com.inventory.util.JPAUtil;

import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;

/**
 * ProductDAO — Data Access Object for Product.
 *
 * Demonstrates how to USE @NamedQueries defined on the Product entity.
 * Each method shows the correct pattern:
 *   - em.createNamedQuery(name, resultType)
 *   - .setParameter(key, value)
 *   - .getResultList() or .getSingleResult() or .executeUpdate()
 */

public class ProductDAO {
	 // CREATE / UPDATE / DELETE

	//Persist a new product. 
	public Product save(Product product) {
		EntityManager em = JPAUtil.getEntityManager();
		EntityTransaction tx = em.getTransaction();
		
		try {
			tx.begin();
			em.persist(product);
			tx.commit();
			System.out.println("Saved: " + product);
			return product;
		}catch(Exception e) {
			if(tx.isActive()) tx.rollback();
			throw e;
		}finally {
			em.close();
		}
	}
	
	//update existing product
	public Product update(Product product) {
		EntityManager em = JPAUtil.getEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Product updated = em.merge(product);
			tx.commit();
			return updated;
		}catch(Exception e) {
			if(tx.isActive()) tx.rollback();
			throw e;
		}finally {
			em.close();
		}
	}
	
	//Delete product by ID
	public void delete(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			 tx.begin();
			 Product p = em.find(Product.class, id);
	            if (p != null) em.remove(p);
	            tx.commit();

		} catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }

	}
	
	// NAMED QUERIES — Basic Retrieval
//	Named Query: "Product.findAll"
//	Returns every product in the table.
	public List<Product> findAll(){
		EntityManager em = JPAUtil.getEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			TypedQuery<Product> query = em.createNamedQuery("Product.findAll",Product.class);
			return query.getResultList();
		}finally {
			em.close();
		}
	}
	
//	Named Query: "Product.findById"
//	Positional-parameter example — :id
	public Optional<Product> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Product> query = em.createNamedQuery("Product.findById", Product.class);
            query.setParameter("id", id);
            return query.getResultStream().findFirst();
        } finally {
            em.close();
        }
    }
	
	//Named Query: "Product.findByName"
	public Optional<Product> findByName(String name) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Product> query = em.createNamedQuery("Product.findByName", Product.class);
            query.setParameter("name", name);
            return query.getResultStream().findFirst();
        } finally {
            em.close();
        }
    }
	
	// Named Query: "Product.findByCategory"
    //Navigates relationship in JPQL: p.category.name
	  public List<Product> findByCategory(String categoryName) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Product> query = em.createNamedQuery("Product.findByCategory", Product.class);
	            query.setParameter("categoryName", categoryName);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	   }
	  
	  
	  //NAMED QUERIES — Price Range

	  //Named Query: "Product.findByPriceRange"
	  //Uses BETWEEN with two parameters.
	  public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Product> query = em.createNamedQuery("Product.findByPriceRange", Product.class);
	            query.setParameter("minPrice", min);
	            query.setParameter("maxPrice", max);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	    }
	  
	  //Named Query: "Product.findUnderPrice
	  public List<Product> findUnderPrice(BigDecimal maxPrice) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Product> query = em.createNamedQuery("Product.findUnderPrice", Product.class);
	            query.setParameter("maxPrice", maxPrice);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	   }

	// NAMED QUERIES — Stock / Inventory
	  //Named Query: "Product.findLowStock"
	  //Finds products at or below the reorder threshold.
	  public List<Product> findLowStock(int threshold) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Product> query = em.createNamedQuery("Product.findLowStock", Product.class);
	            query.setParameter("threshold", threshold);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	   }
	  
	  //Named Query: "Product.findOutOfStock"
	  public List<Product> findOutOfStock() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Product.findOutOfStock", Product.class).getResultList();
	        } finally {
	            em.close();
	        }
	   }
	  
	   // Named Query: "Product.findInStock" 

	  public List<Product> findInStock() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Product.findInStock", Product.class).getResultList();
	        } finally {
	            em.close();
	        }
	    }

	  //NAMED QUERIES — Search & Aggregate
	  //Named Query: "Product.searchByName"
	  //LIKE search (case-insensitive) — CONCAT('%', :keyword, '%')

	  public List<Product> searchByName(String keyword) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Product> query = em.createNamedQuery("Product.searchByName", Product.class);
	            query.setParameter("keyword", keyword);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	    }
	  
	  
//	    Named Query: "Product.countByCategory"
//	     Returns a single Long count.
	     
	    public long countByCategory(String categoryName) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Long> query = em.createNamedQuery("Product.countByCategory", Long.class);
	            query.setParameter("categoryName", categoryName);
	            return query.getSingleResult();
	        } finally {
	            em.close();
	        }
	    }

	    //Named Query: "Product.averagePriceByCategory"
	     
	    public Double averagePriceByCategory(String categoryName) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Double> query = em.createNamedQuery("Product.averagePriceByCategory", Double.class);
	            query.setParameter("categoryName", categoryName);
	            return query.getSingleResult();
	        } finally {
	            em.close();
	        }
	    }

	    
//	    Named Query: "Product.totalInventoryValue"
//	    SUM(price * stockQuantity) across all products.
	     
	    public BigDecimal totalInventoryValue() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<BigDecimal> query = em.createNamedQuery("Product.totalInventoryValue", BigDecimal.class);
	            return query.getSingleResult();
	        } finally {
	            em.close();
	        }
	    }


	  
	  //NAMED QUERIES — Bulk UPDATE / DELETE

	    public int updateStock(Long productId, int newQuantity) {
	        EntityManager em = JPAUtil.getEntityManager();
	        EntityTransaction tx = em.getTransaction();
	        try {
	            tx.begin();
	            int rows = em.createNamedQuery("Product.updateStock")
	                         .setParameter("id", productId)
	                         .setParameter("quantity", newQuantity)
	                         .executeUpdate();
	            tx.commit();
	            return rows;
	        } catch (Exception e) {
	            if (tx.isActive()) tx.rollback();
	            throw e;
	        } finally {
	            em.close();
	        }
	    }
	    
	    public int deleteByCategory(String categoryName) {
	        EntityManager em = JPAUtil.getEntityManager();
	        EntityTransaction tx = em.getTransaction();
	        try {
	            tx.begin();
	            int rows = em.createNamedQuery("Product.deleteByCategory")
	                         .setParameter("categoryName", categoryName)
	                         .executeUpdate();
	            tx.commit();
	            return rows;
	        } catch (Exception e) {
	            if (tx.isActive()) tx.rollback();
	            throw e;
	        } finally {
	            em.close();
	        }
	    }
	    
	    //NATIVE NAMED QUERIES
	    
	    //Named Native Query: "Product.findTopExpensive"
	    //Uses raw SQL with LIMIT — MySQL-specific.

	    public List<Product> findTopExpensive(int limit) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Product.findTopExpensive", Product.class)
	                     .setParameter("limit", limit)
	                     .getResultList();
	        } finally {
	            em.close();
	        }
	    }
	    
	    //Named Native Query: "Product.inventorySummary"
	    //Returns Object[] rows mapped by SqlResultSetMapping.

	    public List<Object[]> getInventorySummary() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Product.inventorySummary").getResultList();
	        } finally {
	            em.close();
	        }
	    }






	  
	

	

	
}
