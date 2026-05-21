package com.example.demo.entity;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.dto.Product;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class InventoryCompensate {
	

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String orderId;
	@CollectionTable(name="product_compansate")
	@ElementCollection(fetch = FetchType.EAGER)
	private List<Product> products = new ArrayList<>();
	//@Enumerated(EnumType.STRING)
	private String status;
	
	
	public void addProduct(Product product) {
		
		this.products.add(product);
	
	}
	
	
} 










