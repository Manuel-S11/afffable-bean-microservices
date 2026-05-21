package com.example.demo.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.InventoryCompensate;

public interface InventoryCompensateDao extends JpaRepository<InventoryCompensate, Long>{
	
	Optional<InventoryCompensate> findByOrderId(String orderId);
	
	
	boolean existsByOrderId(String orderId);
	
}
