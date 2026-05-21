package com.example.demo.dto;

import jakarta.persistence.Embeddable;

@Embeddable
public record Product(
		
		Long productId,
	    String name,
		int quantity
		) {

}
