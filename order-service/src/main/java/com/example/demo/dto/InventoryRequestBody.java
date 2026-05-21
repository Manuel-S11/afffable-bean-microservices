package com.example.demo.dto;

import java.util.Map;

public record InventoryRequestBody(
		String username,
		String accountNumber,
		double totalPrice,
		String orderCode,
		Map<String, Integer> products
		) {
	
}