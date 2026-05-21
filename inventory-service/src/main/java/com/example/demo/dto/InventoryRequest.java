package com.example.demo.dto;

public record InventoryRequest(
		Long productId, int debutQuantity, String userName
		) {

}
