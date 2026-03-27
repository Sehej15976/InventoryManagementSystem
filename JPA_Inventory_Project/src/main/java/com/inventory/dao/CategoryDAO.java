package com.inventory.dao;
import com.inventory.util.JPAUtil;
import com.inventory.entity.Category;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
public class CategoryDAO {
	
	//find new category
	public Category save(Category category) {
		 EntityManager em = JPAUtil.getEntityManager();
	        EntityTransaction tx = em.getTransaction();
	        try {
	            tx.begin();
	            em.persist(category);
	            tx.commit();
	            return category;
	        } catch (Exception e) {
	            if (tx.isActive()) tx.rollback();
	            throw e;
	        } finally {
	            em.close();
	        }

	}
	
	//Named Query: "Category.findAll"
	 public List<Category> findAll() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Category.findAll", Category.class).getResultList();
	        } finally {
	            em.close();
	        }
	 }
	 
//	 Named Query: "Category.findByName"
	 public Optional<Category> findByName(String name) {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            TypedQuery<Category> query = em.createNamedQuery("Category.findByName", Category.class);
	            query.setParameter("name", name);
	            return query.getResultStream().findFirst();
	        } finally {
	            em.close();
	        }
	  }
	 
	 //Named Query: "Category.countProducts"
	 
     //Returns [categoryName, productCount] pairs.
	 
	 public List<Object[]> getProductCountPerCategory() {
	        EntityManager em = JPAUtil.getEntityManager();
	        try {
	            return em.createNamedQuery("Category.countProducts").getResultList();
	        } finally {
	            em.close();
	        }
	}
}
