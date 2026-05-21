package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.TransactionType;
import com.example.demo.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment")
public class AccountController {
	
	private final AccountService  accountService;
	
	
	record DepositWithDrawRequest(String username,
			String accountNumber,
			double amount
			) {}
	
	record AccountCreateRequest(String username) {}
	
	
	record transferRequest(
			String fromUserName,
			String fromAccountNumber,
			String toUsername,
			String toAccountNumber,
			double amount
			) {}
	
	
	@PostMapping("/transfer")
	public ResponseEntity<String> transfer(@RequestBody transferRequest request) {
		
		String returnString = accountService.transfer(request.fromUserName,
				request.fromAccountNumber,
				request.toUsername, 
				request.toAccountNumber,
				request.amount, 
				TransactionType.TRANSFER
				);
		
		return ResponseEntity.status(HttpStatus.OK)
				.body(returnString);
		
	}
	
	
	// http://localhost:8080/api/payment/withDraw
	@PostMapping("/withDraw")
	public Map<String,String> winthDraw(@RequestBody DepositWithDrawRequest request){
		
		return accountService.withDraw(
				request.username,
				request.accountNumber,
				request.amount,
				TransactionType.WITHDRAW
				);
	}
	
	
	// http://localhost:8080/api/payment/deposit
	@PostMapping("/deposit")
	public Map<String, String> deposit(@RequestBody DepositWithDrawRequest request){
		
		return accountService.deposit(
				request.username,
				request.accountNumber,
				request.amount,
				TransactionType.DEPOSIT
				);
		
	}
	
	 //  http://localhost:8080/api/payment/open-account
	@PostMapping("/open-account")
	public ResponseEntity<String> createAccount(@RequestBody AccountCreateRequest request){
		String returnString = accountService.createAccount(request.username);
		
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(returnString);
	}
	


}
