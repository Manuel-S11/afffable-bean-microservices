package com.example.demo.dto;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.example.demo.entity.InventoryStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductInventoryDto {
	
	private String userName;
	private InventoryStatus inventoryStatus;
	private Long productId;
	private String name;
	private int debutQuantity;
	private int quantity;

	public ProductInventoryDto(String userName, InventoryStatus inventoryStatus, Long productId, String name,
			int debutQuantity, int quantity) {
		super();
		this.userName = userName;
		this.inventoryStatus = inventoryStatus;
		this.productId = productId;
		this.name = name;
		this.debutQuantity = debutQuantity;
		this.quantity = quantity;
	}

}
