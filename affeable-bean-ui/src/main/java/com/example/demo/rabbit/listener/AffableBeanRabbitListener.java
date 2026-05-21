package com.example.demo.rabbit.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.demo.dto.OrderCancelDto;
import com.example.demo.dto.OrderFailRequest;
import com.example.demo.dto.PaymentSuccessRequest;
import com.example.demo.info.OrderInfo;
import com.example.demo.info.OrderInfoRepository;
import com.example.demo.info.OrderStatus;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AffableBeanRabbitListener {

	private final OrderInfoRepository orderInfoRepository;

	// Change
	private void changeOrderStatus(OrderStatus orderStatus, String orderId,String message) {

		orderInfoRepository.findByOrderId(orderId).ifPresentOrElse(order -> {

			System.out.println("Order Already Existed");
//			order.setOrderStatus(orderStatus);
//			orderInfoRepository.save(order);

		}, () -> {

			OrderInfo orderInfo = new OrderInfo();
			orderInfo.setOrderId(orderId);
			orderInfo.setOrderStatus(orderStatus);
			orderInfo.setMessage(message);
			orderInfoRepository.save(orderInfo);
		});

	}

	@RabbitListener(queues = "success.order.queue")
	public void orderSuccessListener(PaymentSuccessRequest paymentRequest) {

		System.out.println("\nOrder Success" + paymentRequest + "\n");

		changeOrderStatus(OrderStatus.ORDER_SUCCESS, paymentRequest.orderCode(),"Order Confirmed");

	}

	@RabbitListener(queues = "order.failed.from.inventory.queue")
	public void orderFailListenerFromPaymentFail(OrderCancelDto cancelOrder) {

		
		changeOrderStatus(
				OrderStatus.ORDER_CANCEL,
				cancelOrder.orderCode(), 
				"Insufficient amount for your order"
				);
	}

	// order failed action code block
	@RabbitListener(queues = "fail.order.queue")
	public void orderFailListener(OrderFailRequest failRequest) {

		System.out.println("\nOrder Failed" + failRequest + "\n");

		changeOrderStatus(OrderStatus.ORDER_FAILURE, failRequest.orderId(),"Order Failed");

	}

}
