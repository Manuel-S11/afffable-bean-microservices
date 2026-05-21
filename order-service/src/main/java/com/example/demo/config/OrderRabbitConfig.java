package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderRabbitConfig {

	public static final String EXCHANGE = "saga.exchange";
	public static final String QUEUE = "order.queue";
	public static final String SUCCESS_QUEUE = "success.order.queue";
	public static final String FAIL_QUEUE = "fail.order.queue";
	public static final String ORDER_CANCEL_FROM_INVENTORY_QUEUE="order.failed.from.inventory.queue";
	public static final String ORDER_CANCEL_INVENTORY_FAIL_BINDING_KEY="order.failed.inventory";

	@Bean
	public TopicExchange exchange() {

		return new TopicExchange(EXCHANGE);
	}

	@Bean
	public MessageConverter messageConverter() {

		return new Jackson2JsonMessageConverter();
	}
    
	@Bean
	public Queue OrderCancelInventoryQueue() {
		return new Queue(ORDER_CANCEL_FROM_INVENTORY_QUEUE);
	}
	
	@Bean
	public Queue failOrderQueue() {
		return new Queue(FAIL_QUEUE);
	
	}

	@Bean
	public Queue orderQueue() {

		return new Queue(QUEUE);
	}

	@Bean
	public Queue successOrderQueue() {

		return new Queue(SUCCESS_QUEUE);

	}
	
	@Bean
	public Binding OrderCancelBinding(Queue OrderCancelInventoryQueue, TopicExchange exchange) {
		
		return BindingBuilder
				.bind(OrderCancelInventoryQueue)
				.to(exchange)
				.with(ORDER_CANCEL_INVENTORY_FAIL_BINDING_KEY);
	}

	@Bean
	public Binding failOrderBindind(Queue failOrderQueue, TopicExchange exchange) {
		
		return BindingBuilder
				.bind(failOrderQueue)
				.to(exchange)
				.with("order.failed");
	}
	
	@Bean
	public Binding binding(Queue orderQueue, TopicExchange exchange) {

		return BindingBuilder
				.bind(orderQueue)
				.to(exchange)
				.with("order.created");
	}

	@Bean
	public Binding successOrderbinding(Queue successOrderQueue, TopicExchange exchange) {

		return BindingBuilder
				.bind(successOrderQueue)
				.to(exchange)
				.with("order.success");
	}

}