package com.example.demo.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.TopicExchange;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;

@Configuration
public class RabbitMqConfig {

	public static final String EXCHANGE = "saga.exchange";
	public static final String PAYMENT_QUEUE = "payment.processing.queue";
	public static final String ROUTING_KEY_INVENTORY_SUCCES= "inventory.stock.decreased";
	public static final String INVENTORY_FAIL_QUEUE="inventory.fial.queue";
	public static final String ROUTING_KEY_INVENTORY_FAILURE="inventory.outofstock";
	public static final String INVENTORY_COMPENSATION_QUEUE="inventory.compensation.queue";
	public static final String INVENTORY_COMPENSATION_BINDING_KEY="inventory.compensation";

	@Bean
	public TopicExchange sagaExchange() {

		return new TopicExchange(EXCHANGE);
	}

	@Bean
	public Queue paymentQueue() {
		return new Queue(PAYMENT_QUEUE);
	}
	
	@Bean
	public Queue inventoryFailQueue() {
		return new Queue(INVENTORY_FAIL_QUEUE);
	}
	
	@Bean
	public Queue compensationQueue() {
		return new Queue(INVENTORY_COMPENSATION_QUEUE);
	}
	
	@Bean
	public Binding compensationBinding(
			Queue compensationQueue,
			TopicExchange sagaExchange
			) {
		
		return BindingBuilder.bind(compensationQueue)
				.to(sagaExchange)
				.with(INVENTORY_COMPENSATION_BINDING_KEY);		
		
	}
	
	@Bean
	public Binding bindingInventoryFailure(
			Queue inventoryFailQueue,
			TopicExchange sagaExchange
			) {
		
		return BindingBuilder.bind(inventoryFailQueue)
				.to(sagaExchange)
				.with(ROUTING_KEY_INVENTORY_FAILURE);
		
	}
	
	@Bean
	public Binding bindingPayment(
			Queue paymentQueue, 
			TopicExchange sagaExchange) {
		
		return BindingBuilder.bind(paymentQueue)
				.to(sagaExchange)
				.with(ROUTING_KEY_INVENTORY_SUCCES);
		
		
	}
	
	

	@Bean
	public MessageConverter messageConverter() {

		return new Jackson2JsonMessageConverter();
	}
	
	

}
