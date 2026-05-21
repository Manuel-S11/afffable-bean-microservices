package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.InventoryRequest;
import com.example.demo.service.ProductInventoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory")
public class InventoryApiController {

	private final ProductInventoryService inventoryService;


	// http://localhost:8080/api/inventory/debut  
	@PostMapping("/debut")
	public ResponseEntity<String> debutQuantity(
			@RequestBody InventoryRequest request
			){
		
		String returnString = inventoryService.debutQuantity(
				request.productId(),
				request.debutQuantity(),
				request.userName());
		
		return new ResponseEntity(returnString, HttpStatus.OK);
		
	}

}
