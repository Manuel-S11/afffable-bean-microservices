package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.security.AuthService;
import com.nimbusds.jose.JOSEException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired
	private AuthService authService;

	record RegisterDto(String userName, String password, String email) {}

	record LoginDto(String userName, String password) {}

	record loginResponse(String token) {}

	// http://localhost:8080/api/auth/login
	@PostMapping("/login")
	public ResponseEntity<loginResponse> login(@RequestBody LoginDto dto) throws JOSEException {

		String returnString = authService.login(dto.userName, dto.password);

		return ResponseEntity.ok().body(new loginResponse(returnString));

	}

	@PostMapping("/register")
	public ResponseEntity<String> register(@RequestBody RegisterDto dto) {

		String returnString = authService.register(dto.userName, dto.password, dto.email);

		return ResponseEntity.status(HttpStatus.CREATED).body(returnString);

	}

}
