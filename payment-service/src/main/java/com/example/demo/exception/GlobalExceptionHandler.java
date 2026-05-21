package com.example.demo.exception;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler{
	
	@ExceptionHandler({
		CustomAccountNotFoundException.class,
		InsufficientAmountException.class
	})
	public ResponseEntity globalExceptionHandler(Exception e,
			WebRequest request
			) throws Exception{
		
		Map body = Map.of("status", HttpStatus.BAD_REQUEST.value(),
				"Error-message", Objects.nonNull(e) ? e.getMessage() : "Unknown Error, Contanct the Provider",
				"OccurAt",LocalDateTime.now()
				);
		
		return handleExceptionInternal(e, body, new HttpHeaders(),
				HttpStatus.BAD_GATEWAY, request
				);
		
		
	}
	
	

}
