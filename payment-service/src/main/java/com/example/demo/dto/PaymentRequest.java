package com.example.demo.dto;

public record PaymentRequest(

		String fromUserName,
		String fromAccountNumber, 
		double amount,
		String orderCode) {

}
