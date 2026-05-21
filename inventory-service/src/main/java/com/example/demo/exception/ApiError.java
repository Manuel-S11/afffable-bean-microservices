package com.example.demo.exception;

import java.time.LocalDateTime;

public record ApiError(
		int erroCode,
		String errorMessage,
		LocalDateTime occurAt
		) {

}
