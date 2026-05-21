package com.example.demo.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.config.OrderRabbitConfig;
import com.example.demo.dao.OrderDao;
import com.example.demo.dto.InventoryCompensationDto;
import com.example.demo.dto.InventoryFailRequest;
import com.example.demo.dto.OrderCancelDto;
import com.example.demo.dto.OrderFailRequest;
import com.example.demo.dto.PaymentSuccessRequest;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class OrderRabbitListenerService {
	
	private final OrderDao orderDao;
	private final RabbitTemplate rabbitTemplate;
	
	
	private Order changeOrderStatus(String orderCode, OrderStatus status) {
		Order order = orderDao.findByOrderCode(orderCode).get();
		order.setOrderStatus(status);
		orderDao.save(order);
		return order;
	}
	
	@RabbitListener(queues = "inventory.compensation.queue")
	public void paymentFailListener(InventoryCompensationDto inventoryCompensationDto) {
		
		Order order = changeOrderStatus(inventoryCompensationDto.orderId(),OrderStatus.CANCEL);
		
		
		var orderCancel = new OrderCancelDto(order.getOrderCode(), inventoryCompensationDto.message());
		
		rabbitTemplate.convertAndSend(
				OrderRabbitConfig.EXCHANGE,
				OrderRabbitConfig.ORDER_CANCEL_INVENTORY_FAIL_BINDING_KEY,
				orderCancel);
		
	}
	

	@RabbitListener(queues = "payment_success_queue")
	public void paymentSuccessListener(PaymentSuccessRequest paymentRequest) {
		
		
		Order order = changeOrderStatus(paymentRequest.orderCode(),OrderStatus.SUCCESS);
		
		var orderSuccess = new PaymentSuccessRequest(order.getOrderCode());
		rabbitTemplate.convertAndSend(
				OrderRabbitConfig.EXCHANGE,
				"order.success",
				orderSuccess
				);

//		System.out.println("\n\nOrder Completed======================================================\n\n"
//				+ paymentRequest.orderCode());
	}
	
	@RabbitListener(queues = "inventory.fial.queue")
	public void inventoryFailListener(InventoryFailRequest failRequest) {
		
		
//		Order order = orderDao.findByOrderCode(failRequest.orderId()).get();
//		order.setOrderStatus(OrderStatus.CANCEL);
//		orderDao.save(order);
		Order order = changeOrderStatus(failRequest.orderId(),OrderStatus.CANCEL);
		
	    var orderFailReqeust =
	    		new OrderFailRequest(failRequest.orderId(), failRequest.message());
	    
	    		rabbitTemplate.convertAndSend(
	    				OrderRabbitConfig.EXCHANGE,
	    				"order.failed",
	    				orderFailReqeust
	    				);
		
	}
	


}


//@RabbitListener(queues = "payment_success_queue")
//public void paymentSuccessListener(PaymentSuccessRequest paymentRequest) {
//
//    Order order = orderDao.findByOrderCode(paymentRequest.orderCode())
//            .orElse(null);
//
//    if (order == null) {
//        System.out.println("Order not found: " + paymentRequest.orderCode());
//        return;
//    }
//
//    if (order.getOrderStatus() == OrderStatus.SUCCESS) {
//        return;
//    }
//
//    order.setOrderStatus(OrderStatus.SUCCESS);
//    orderDao.save(order);
//
//    rabbitTemplate.convertAndSend(
//            OrderRabbitConfig.EXCHANGE,
//            "order.success",
//            new PaymentSuccessRequest(order.getOrderCode())
//    );
//}
//



