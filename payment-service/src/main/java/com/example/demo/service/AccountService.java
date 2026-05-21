package com.example.demo.service;
import com.example.demo.config.PaymentRabbitMqConfig;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Map;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dao.AccountDao;
import com.example.demo.dao.TransactionDao;
import com.example.demo.dto.PaymentFailDto;
import com.example.demo.dto.PaymentRequest;
import com.example.demo.dto.PaymentSuccessRequest;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.TransactionType;
import com.example.demo.exception.CustomAccountNotFoundException;
import com.example.demo.exception.InsufficientAmountException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

	private final PaymentRabbitMqConfig paymentRabbitMqConfig;
	private final AccountDao accountDao;
	private final TransactionDao transactionDao;
	private final RabbitTemplate rabbitTemplate;
	
	

	private String getMessage(Exception e) {
		String message = "";
		
		if(e instanceof AccountNotFoundException) {
			message = "Account Not Found!!";
		}
		if(e instanceof InsufficientAmountException) {
			message = "Insufficient Amount!!";
		}
		return message;
	}


	@RabbitListener(queues = "payment.processing.queue")
	@Transactional
	public void paymentRequestListenerFromInventory(PaymentRequest paymentRequest) {
		
		System.out.println("PaymentRequest::=============== " + paymentRequest);

		try {

			withDraw(
					paymentRequest.fromUserName(), paymentRequest.fromAccountNumber(), paymentRequest.amount(), 
					TransactionType.TRANSFER);
			
			var paymentSuccessRequest = new PaymentSuccessRequest(paymentRequest.orderCode());
			rabbitTemplate.convertAndSend(
					PaymentRabbitMqConfig.EXCHANGE,
					PaymentRabbitMqConfig.PAYMENT_SUCCESS_ROUTING_KEY,
					paymentSuccessRequest
					);

		} catch (Exception e) {

			var paymentFail = new PaymentFailDto(paymentRequest.orderCode(), getMessage(e));
			
			rabbitTemplate.convertAndSend(
					PaymentRabbitMqConfig.EXCHANGE,
					PaymentRabbitMqConfig.PAYMENT_FAIL_ROUTING_KEY,
					paymentFail
					);
			
		}
	
//		deposit(
//				"john",
//				"AFFABLEBEAN-JOHN164339",
//			    paymentRequest.amount(),
//			    TransactionType.TRANSFER
//			);
//		
		
		// exchange, routing Key, body
		
	}

	
	
	@Transactional
	public String transfer(String fromUserName, String fromAccountNumber, String toUsername, String toAccountNumber,
			double amount, TransactionType transactionType) {

		withDraw(fromUserName, fromAccountNumber, amount, transactionType);
		deposit(toUsername, toAccountNumber, amount, transactionType);

		return "success Transfter";
	}

	public Map<String, String> withDraw(String username, String accountNumber, double amount,
			TransactionType transactionType) {

		Account account = accountDao.findByUsernameAndAccountNumber(username, accountNumber)
				.orElseThrow(CustomAccountNotFoundException::new);

		if (account.getAmount().doubleValue() < amount) {

			throw new InsufficientAmountException();
		}

		account.setAmount(account.getAmount().subtract(BigDecimal.valueOf(amount)));

		Transaction ts = new Transaction();
		ts.setType(transactionType);
		account.addTransaction(transactionDao.save(ts));
		accountDao.saveAndFlush(account);

		return Map.of("account-name", account.getAccountNumber(), "userName:", account.getUsername(), "transaction",
				"WITHDRAW", "currentAmmount", String.valueOf(account.getAmount().doubleValue()));

	}

	public Map<String, String> deposit(String username, String accountNumber, double amount,
			TransactionType transactionType) {

		Account account = accountDao.findByUsernameAndAccountNumber(username.trim(), accountNumber.trim())
				.orElseThrow(CustomAccountNotFoundException::new);

		Transaction ts = new Transaction();
		ts.setType(transactionType);

		account.setAmount(account.getAmount().add(BigDecimal.valueOf(amount)));
		account.addTransaction(transactionDao.save(ts));
		accountDao.saveAndFlush(account);

		return Map.of("account-name", account.getAccountNumber(), "userName:", account.getUsername(), "transaction",
				"DEPOSIT", "currentAmmount", String.valueOf(account.getAmount().doubleValue()));

	}

	public String createAccount(String username) {

		Account account = new Account();
		account.setAccountNumber(generatedAccountNumber(username));

		account.setUsername(username);
		account.setAmount(BigDecimal.valueOf(0));

		Transaction transaction = new Transaction();
		transaction.setType(TransactionType.CREAT_ACCOUNT);

		account.addTransaction(transactionDao.save(transaction));
		accountDao.save(account);

		return "%s | successfully | created | %s |account".formatted(username, account.getAccountNumber());

	}

	private String generatedAccountNumber(String username) {

		SecureRandom random = new SecureRandom();
		int num = random.nextInt(100000) + 100000;

		return new StringBuilder().append("AFFABLEBEAN-").append(username.toUpperCase()).append(num).toString();

	}

	
}
