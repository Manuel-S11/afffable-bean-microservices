package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.ProductDao;
import com.example.demo.entity.Product;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
	
    private final ProductDao productDao;
        
    public List<Product> ListProductByCategoryName(String categoryName){
    	
    	return productDao.listProductByCategoryName(categoryName);
    }
    
    public Product getProductById(Long id) {
    	
    	return productDao.findById(id).orElseThrow();
    }
    
    

}
