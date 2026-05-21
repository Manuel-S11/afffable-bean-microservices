package com.example.demo.service;

import java.util.List;
import java.util.Objects;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.example.demo.cart.CartItem;
import com.example.demo.cart.CartService;
import com.example.demo.client.AuthClient;
import com.example.demo.client.OrderClient;
import com.example.demo.client.ProductClient;
import com.example.demo.dto.LoginDto;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.OrderFailRequest;
import com.example.demo.dto.OrderItem;
import com.example.demo.dto.OrderRequest;
import com.example.demo.dto.PaymentSuccessRequest;
import com.example.demo.dto.ProductDto;
import com.example.demo.info.OrderInfo;
import com.example.demo.info.OrderInfoRepository;
import com.example.demo.info.OrderStatus;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AffableBeanService {

	private final ProductClient productClient;
	
	private final AuthClient authClient;
	
	private final OrderClient orderClient;
	
	private final CartService cartService;
	
	
	public List<ProductDto> listAllProducts(String name){
		
		return productClient.listAllProducts(name);
		
	}
	
	public ProductDto getProductById(long id) {
		
		return productClient.getProductById(id);
	}
	
	private OrderItem toOrderItem(CartItem cartItem) {
		
		return new OrderItem(
				cartItem.getName(),
				cartItem.getQuantity(),
				cartItem.getPrice());
		
	}
	
	public String checkout(String username,String passsword, String accountNumber,String orderId) {
		
		LoginDto login = new LoginDto(username,passsword);
		
		ResponseEntity<LoginResponse> response =  authClient.login(login);
		
		if(response.getStatusCode().is2xxSuccessful()
				&& Objects.nonNull(response.getBody().token())
				) {
			
			String jwtToken = "Bearer " + response.getBody().token();
			List<OrderItem> orderItems = cartService.getMyCart()
					.getCartItems()
					.stream()
					.map(this::toOrderItem)
					.toList();
			
			OrderRequest request = new OrderRequest(username,orderItems,accountNumber,orderId);
					
			
			orderClient.createOrder(jwtToken,request);
			
			cartService.deleteCart();
			//System.out.println("Token:" + response.getBody().token());
			
		}else {
//			throw new TransportException(new IOException());
			System.out.println("Transport Error");
		}
		
		
		return "check success";
	}
	
	

	
}
