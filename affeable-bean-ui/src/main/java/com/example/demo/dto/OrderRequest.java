package com.example.demo.dto;

import java.util.List;


public record OrderRequest(
		String username, 
		List<OrderItem> orderItems,
		String accountNumber,
		String orderId
		) {

}
