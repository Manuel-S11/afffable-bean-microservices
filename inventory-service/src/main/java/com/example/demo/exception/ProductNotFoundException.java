package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ProductNotFoundException extends ResponseStatusException{
	
	public ProductNotFoundException() {
		super(HttpStatus.BAD_REQUEST,"Product not found");
		
	}

}
