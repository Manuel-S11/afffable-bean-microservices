package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ProductDto;
import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/backend")
public class ProductController {
	
	private final ProductService productService;
	
	
    private ProductDto toDto(Product product) {
    	
    	return new ProductDto(
    			product.getId(),
    			product.getName(),
    			product.getPrice(),
    			product.getDescription(),
    			product.getLastUpdate(),
    			product.getCategory().getName()
    			);
    	
    }
	
	@GetMapping("/products/{name}")
	public List<ProductDto> listAllProducts(
			@PathVariable("name")String name){
		
		return productService.ListProductByCategoryName(name)
				.stream()
				.map(this::toDto)
				.toList();
	}
	
	@GetMapping("/products/product/{id}")
	public ProductDto getProductById(@PathVariable("id")Long id) {
		
		return toDto(productService.getProductById(id));
	}
	

}
