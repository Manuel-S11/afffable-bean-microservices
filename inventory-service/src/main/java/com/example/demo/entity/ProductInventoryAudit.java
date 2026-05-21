package com.example.demo.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ProductInventoryAudit {

	// who when what
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String userName;
	private int debutQuantity; // if 5 and inventoryStatus is add
	@CreationTimestamp
	private LocalDateTime createdAt;
	@Enumerated(EnumType.STRING)
	private InventoryStatus inventoryStatus;

	@ManyToOne(cascade = CascadeType.PERSIST)
	private ProductInventory productInventory;

	public ProductInventoryAudit(String userName, int debutQuantity, InventoryStatus inventoryStatus) {
		super();
		this.userName = userName;
		this.debutQuantity = debutQuantity;
		this.inventoryStatus = inventoryStatus;
	}

}
