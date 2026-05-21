package com.example.demo.cart;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

// implements Serializable => To use Redis (memory database,
@Data
@AllArgsConstructor
public class CartItem implements Serializable{
	
	
	private Long id;
	private String name;
	private int quantity;
    private double price;
   
	
}
