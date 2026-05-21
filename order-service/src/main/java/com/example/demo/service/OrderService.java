package com.example.demo.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.example.demo.dao.OrderDao;
import com.example.demo.dto.InventoryRequestBody;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.OrderStatus;

import lombok.RequiredArgsConstructor;

/*
   http://  //synchronous
   send and listen - jms://  // asynchronous

*/
@Service
@RequiredArgsConstructor
public class OrderService {
	
	
	private final OrderDao orderDao;
	private final RabbitTemplate rabbitTemplate;
	
	private String token;
	
	public record InventoryRequest(
			Long productId,
			int debutQuantity,
			String userName) {
		
	}
	
	public String saveOrder(
			String username, 
			List<OrderItem> orderItems, 
			String accountNumber,
			String orderId) {

		
//		,String token
//		this.token = token;
		Order order = new Order(orderId,OrderStatus.PENDING, username);
		orderItems.stream()
		.forEach(item -> order.addOrderItem(item)); // order::addOrderItem
		orderDao.save(order);
		
		/*
		  exchange, bindingkey, body
		*/
		double total = 0;
		Map<String, Integer> inventoryProducts = new HashMap<>();
		for(OrderItem item:orderItems) {
			
			inventoryProducts.put(item.name(), item.quantity());
			total += item.price();
			
		}
		
		var requestBody = new InventoryRequestBody(
				username,
				accountNumber,
				total,
				order.getOrderCode(),
				inventoryProducts);
		
		rabbitTemplate.convertAndSend("saga.exchange","order.created",requestBody);
		
		
		return "sucessfully created new Order!!";
	}
	

}


//private String generatedOrderCode(String username) {
//
//SecureRandom random = new SecureRandom();
//int code = random.nextInt(1000) + 1000;
//LocalDate date = LocalDate.now();
//
//return new StringBuffer()
//		.append("AFFABLE-BEAN")
//		.append(date.toString())
//		.append(username.toUpperCase())
//		.append(String.valueOf(code))
//		.toString();
//}
//


//int num = 5;
//double num2 = 2.3;  the art of casting
//
//num = (int) (num + num2);
//num += num2;

