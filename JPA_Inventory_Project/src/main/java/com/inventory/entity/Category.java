package com.inventory.entity;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.NamedQueries;
@Entity
@Table(name = "categories")

@NamedQueries({
	@NamedQuery(
			name = "Category.findAll",
			query = "SELECT c FROM Category c ORDER BY c.name"
	),
	@NamedQuery(
			name = "Category.findByName",
			query = "SELECT c FROM Category c WHERE c.name = :name"
	),
	@NamedQuery(
			name = "Category.countProducts",
			query = "SELECT c.name, COUNT(p) FROM Category c JOIN c.products p GROUP BY c.name"
	)
})
public class Category {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "name", nullable = false, unique = true, length = 100)
	private String name;
	 
	@Column(name = "description", length = 255)
	private String description;
	
	// One category has many products
	@OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Product> products = new ArrayList<>();
	
	//Constructors
	 public Category() {}

	 public Category(String name, String description) {
	        this.name        = name;
	        this.description = description;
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

	 public List<Product> getProducts() {
		 return products;
	 }

	 public void setProducts(List<Product> products) {
		 this.products = products;
	 }

	 @Override
	 public String toString() {
		return "Category [id=" + id + ", name=" + name + "]";
	 }
	 
	 

}
