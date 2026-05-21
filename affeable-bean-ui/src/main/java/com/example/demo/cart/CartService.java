package com.example.demo.cart;

import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

import com.example.demo.dto.ProductDto;

@Service
public class CartService {

	private final CartRepository cartRepository;
	
	public void deleteCart() {
		cartRepository.deleteById(getBrowserSessionId());
	}

	// 1. Clean Constructor: Only inject dependencies
	public CartService(CartRepository cartRepository) {
		this.cartRepository = cartRepository;
	}

	public Cart getMyCart() {
		String sessionId = getBrowserSessionId();
		return cartRepository.findById(sessionId).orElseGet(() -> {
			Cart newCart = new Cart();
			newCart.setId(sessionId);
			// Don't necessarily need to save yet, just return it
			return newCart;
		});
		
	}

	public void addToCart(ProductDto productDto) {
		String sessionId = getBrowserSessionId();

		// 2. Find or Create logic
		Cart cart = cartRepository.findById(sessionId).orElseGet(() -> {
			Cart newCart = new Cart();
			newCart.setId(sessionId);
			return newCart;
		});

		cart.addItem(toCartItem(productDto));

		// 3. Save to Redis/DB
		cartRepository.save(cart);
	}

	private CartItem toCartItem(ProductDto productDto) {
		return new CartItem(productDto.id(), productDto.name(), 1, productDto.price());
	}

	private String getBrowserSessionId() {
		return RequestContextHolder.currentRequestAttributes().getSessionId();
	}

	public void increaseQuantity(Long id) {

		Cart cart = getMyCart();

		cart.getCartItems().stream()
		.map(item -> {

			if (item.getId() == id) {
				item.setQuantity(item.getQuantity() + 1);
			}
			return item;

		}).collect(Collectors.toSet());
		
		cartRepository.save(cart);

	}
	
	
	public void removeCartItems(Long id) {
		
		Cart cart = getMyCart();
		cart.removeItem(id);
		
		cartRepository.save(cart);
		
	}

	public void decreaseQuantity(Long id) {
		
		Cart cart = getMyCart();
		cart.getCartItems().stream()
		.map(item -> {
			
			if(item.getId() == id && item.getQuantity() > 1) {
				item.setQuantity(item.getQuantity() - 1);
			}
			return item;
		}).collect(Collectors.toSet());
		
		cartRepository.save(cart);
		
	}
	
	
	public void clearCart() {
		cartRepository.deleteById(getBrowserSessionId());
	}

}