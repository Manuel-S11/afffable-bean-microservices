package com.example.demo.cart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import lombok.Data;

@Data
@RedisHash("Cart")
public class Cart {

	@Id
	private String id;
	private Set<CartItem> cartItems = new HashSet();

	public void addItem(CartItem item) {

		cartItems.add(item);
	}

	public void removeItem(long productId) {

		this.cartItems.removeIf(item -> item.getId() == productId);
	}
	
	
	


}
