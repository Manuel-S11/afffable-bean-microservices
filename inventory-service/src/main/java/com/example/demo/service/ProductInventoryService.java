package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.config.RabbitMqConfig;
import com.example.demo.dao.InventoryCompensateDao;
import com.example.demo.dao.ProductInventoryAuditDao;
import com.example.demo.dao.ProductInventoryDao;
import com.example.demo.dto.InventoryCompensationDto;
import com.example.demo.dto.InventoryFailRequest;
import com.example.demo.dto.InventoryRequestBody;
import com.example.demo.dto.PaymentFailDto;
import com.example.demo.dto.PaymentRequest;
import com.example.demo.dto.Product;
import com.example.demo.entity.InventoryCompensate;
import com.example.demo.entity.InventoryStatus;
import com.example.demo.entity.ProductInventory;
import com.example.demo.entity.ProductInventoryAudit;
import com.example.demo.exception.OutOfStockException;
import com.example.demo.exception.ProductNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class ProductInventoryService {

	@Autowired
	private ProductInventoryAuditDao productInventoryAuditDao;
	@Autowired
	private ProductInventoryDao productInventoryDao;
	@Autowired
	private InventoryCompensateDao inventoryCompensateDao;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	public List<ProductInventory> listAllProductInventory() {

		return productInventoryDao.findAll();
	}

	// debut Quantity(long productId, int debutQuantity, String userName{
	public String debutQuantity(Long productId, int debutQuantity, String userName) {

		ProductInventory beforeDebutProduct = findProducInventoryById(productId);

		if (beforeDebutProduct.getQuantity() < debutQuantity) {
			throw new OutOfStockException();
		}
		beforeDebutProduct.setQuantity(beforeDebutProduct.getQuantity() - debutQuantity);

		beforeDebutProduct = productInventoryDao.saveAndFlush(beforeDebutProduct);

		ProductInventoryAudit inventoryAudit = new ProductInventoryAudit(userName, debutQuantity,
				InventoryStatus.DEBUT);

		inventoryAudit.setProductInventory(beforeDebutProduct);

		productInventoryAuditDao.save(inventoryAudit);

		return "success debut product";

	}

	@RabbitListener(queues = "payment.fail.queue")
	@Transactional
	public void inventoryCompansateFromPaymentFail(PaymentFailDto paymentFail) {

		System.out.println("\n\nInventory Compensation :::::::::::::::::::::::::::::::::\n\n");

		Optional<InventoryCompensate> compansateOptional = inventoryCompensateDao.findByOrderId(paymentFail.orderId());

		if (compansateOptional.isPresent()) {

			InventoryCompensate inventoryCompensate = compansateOptional.get();

			List<Product> compansateList = inventoryCompensate.getProducts();

			if ("Compensate".equals(inventoryCompensate.getStatus())) {
				System.out.println("\n\nProducts Already Compensated at this Transaction\n\n");
				return;
			}

			for (Product product : compansateList) {
				ProductInventory productInventory = productInventoryDao.findByName(product.name()).get();
				int currentQuantity = productInventory.getQuantity();
				int updateQuantity = currentQuantity + product.quantity();

//				productInventory =  productInventoryDao.saveAndFlush(productInventory);

				productInventory.setQuantity(updateQuantity);
				ProductInventoryAudit productInventoryAudit = new ProductInventoryAudit();

				productInventoryAudit.setDebutQuantity(product.quantity());

				productInventoryAudit.setInventoryStatus(InventoryStatus.COMPENSATE);

				productInventoryAudit.setProductInventory(productInventory);
				productInventoryAuditDao.save(productInventoryAudit);

			}

			inventoryCompensate.setStatus("Compensate");
			
			System.out.println("\n\n\nOrderCompensationSuccess :::::::::::::::::: " + paymentFail + "\n\n\n\n");
			
			var comDto = new InventoryCompensationDto(
					paymentFail.orderId(),
					paymentFail.message());
			
			rabbitTemplate.convertAndSend(
					RabbitMqConfig.EXCHANGE,
				    RabbitMqConfig.INVENTORY_COMPENSATION_BINDING_KEY,
				    comDto
					);

		}

	}

	private ProductInventory findProducInventoryById(long id) {

		return productInventoryDao.findByProductId(id)

				.orElseThrow(ProductNotFoundException::new);
	}

	@Transactional
	@RabbitListener(queues = "order.queue")
	public void handleRabbitMqInventoryRequestFromOrder(InventoryRequestBody inventoryRequest) {

		System.out.println("Inventory Debut Rabbit Listener::" + inventoryRequest);

		String orderCode = inventoryRequest.orderCode();

		// Duplicate Message Protection (Idempotency)
		if (inventoryCompensateDao.existsByOrderId(orderCode)) {

			System.out.println("Order already processed : " + orderCode);
			return;
		}

		InventoryCompensate inventoryCompensate = new InventoryCompensate();

		List<Product> productList = new ArrayList<>();

		inventoryCompensate.setOrderId(orderCode);

		Map<String, Integer> products = inventoryRequest.products();

		// ==============================
		// STEP 1 : VALIDATE ALL PRODUCTS
		// ==============================

		boolean isAllStockAvailable = true;

		String errorMessage = "";

		for (String key : products.keySet()) {

			Optional<ProductInventory> inventoryOptional = productInventoryDao.findByName(key);

			// Product Not Found
			if (inventoryOptional.isEmpty()) {

				isAllStockAvailable = false;

				errorMessage = "Product Not Found : " + key;

				break;
			}

			ProductInventory inventory = inventoryOptional.get();

			int requestQuantity = products.get(key);

			// Out Of Stock
			if (inventory.getQuantity() < requestQuantity) {

				isAllStockAvailable = false;

				errorMessage = "Out Of Stock : " + key;

				break;
			}

			// Temporary Save For Compensation
			Product product = new Product(

					inventory.getProductId(), key, requestQuantity

			);

			productList.add(product);
		}

		// ======================================
		// STEP 2 : ALL SUCCESS -> DEBIT INVENTORY
		// ======================================

		if (isAllStockAvailable) {

			for (Product product : productList) {

				ProductInventory inventory = productInventoryDao.findByName(product.name()).get();

				inventory.setQuantity(

						inventory.getQuantity() - product.quantity()

				);

				ProductInventoryAudit audit = new ProductInventoryAudit(

						inventoryRequest.username(), product.quantity(), InventoryStatus.DEBUT

				);

				audit.setProductInventory(inventory);

				productInventoryAuditDao.save(audit);

				System.out.println("%s items : %s".formatted(product.name(), product.quantity()));
			}

			// Save Compensation Data
			inventoryCompensate.setProducts(productList);

			inventoryCompensate.setStatus("Pending");

			inventoryCompensateDao.save(inventoryCompensate);

			// Send Payment Request ONLY ONCE
			var paymentRequest = new PaymentRequest(

					inventoryRequest.username(), inventoryRequest.accountNumber(), inventoryRequest.totalPrice(),
					inventoryRequest.orderCode()

			);

			rabbitTemplate.convertAndSend(

					RabbitMqConfig.EXCHANGE, RabbitMqConfig.ROUTING_KEY_INVENTORY_SUCCES, paymentRequest

			);

			System.out.println("Inventory Success -> Payment Requested");
		}

		// ======================================
		// STEP 3 : FAILURE
		// ======================================

		else {

			System.out.println(errorMessage);

			var inventoryFailRequest = new InventoryFailRequest(orderCode);

			rabbitTemplate.convertAndSend(

					RabbitMqConfig.EXCHANGE, RabbitMqConfig.ROUTING_KEY_INVENTORY_FAILURE, inventoryFailRequest

			);
		}
	}

	// RabbitMQ

//	@Transactional
//	@RabbitListener(queues = "order.queue")
//	public void handleRabbitMqInventoryRequestFromOrder(InventoryRequestBody inventoryRequest) {
//
//		System.out.println("Inventory Debut Rabbit Listener::" + inventoryRequest);
//
//		String orderCode = inventoryRequest.orderCode();
//		
//		InventoryCompensate inventoryCompensate = new InventoryCompensate();
//		List<Product> productList = new ArrayList<>();
//		
//		inventoryCompensate.setOrderId(orderCode);
//	
//		Map<String, Integer> products = inventoryRequest.products();
//		for (String key : products.keySet()) {
//
//			ProductInventory inventory = productInventoryDao.findByName(key).orElseThrow();
//
//			try {
//				if (inventory.getQuantity() < products.get(key)) {
//
//					System.out.println("OutOfStock!"); // Rabbit --> OrderCancel
//
//					throw new RuntimeException();
//				} else {
//
//					inventory.setQuantity(inventory.getQuantity() - products.get(key));
//
//					ProductInventoryAudit audit = new ProductInventoryAudit(inventoryRequest.username(), products.get(key),
//							InventoryStatus.DEBUT);
//					
//					audit.setProductInventory(inventory);
//					productInventoryAuditDao.save(audit);
//					
//					
//					// For compensation------
//					Product product = new Product(
//							inventory.getProductId(),
//							key,
//							products.get(key));
//					productList.add(product);
//					
	////
//					var paymentRequest = new PaymentRequest(
//
//							inventoryRequest.username(), inventoryRequest.accountNumber(), inventoryRequest.totalPrice(),
//							inventoryRequest.orderCode()
//
//					);
//
//					rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.ROUTING_KEY_INVENTORY_SUCCES,
//							paymentRequest);
//
//				}
//
//			} catch (Exception e) {
//
//				var inventoryFailRequest = new InventoryFailRequest(orderCode);
//				rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.ROUTING_KEY_INVENTORY_FAILURE,
//						inventoryFailRequest);
//			}
//
	////			audit.setProductInventory(inventory);
//
	////			productInventoryDao.saveAndFlush(inventory);
//
//			System.out.println("%s items: %s".formatted(key, products.get(key)));
//
//		}
//
//		inventoryCompensate.setProducts(productList);
//		inventoryCompensate.setStatus("Pending");
//		if(!inventoryCompensateDao.existsByOrderId(inventoryRequest.orderCode())) {
//			inventoryCompensateDao.save(inventoryCompensate);
//		}
//		
//		
//	}

}
