package com.example.demo.client;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.example.demo.dto.LoginDto;
import com.example.demo.dto.LoginResponse;



@HttpExchange(url = "http://DISTRIBUTED-SECURITY-DEMO/api/auth")
public interface AuthClient {
	
	@PostExchange("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginDto dto);

}
