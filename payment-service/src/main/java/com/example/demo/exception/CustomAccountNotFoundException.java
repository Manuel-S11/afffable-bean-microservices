package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


public class CustomAccountNotFoundException extends ResponseStatusException{

	
	
	public CustomAccountNotFoundException() {
		super(HttpStatus.NOT_FOUND,"Account doesn't Found");
	}
	
	

}
