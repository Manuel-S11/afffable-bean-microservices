package com.example.demo.controller;

import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.PostExchange;

import com.example.demo.cart.CartItem;
import com.example.demo.cart.CartService;
import com.example.demo.dto.ProductDto;
import com.example.demo.info.OrderInfo;
import com.example.demo.info.OrderInfoRepository;
import com.example.demo.info.OrderStatus;
import com.example.demo.service.AffableBeanService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/affable-bean/ui")
public class AffableBeanController {
	
	private final CartService cartService;
	
	private final AffableBeanService affableBeanService;
	
	private String currentCategoryName;
	
	@GetMapping("/home")
	public String home() {
		return "home";
	}
	
	// /affable-bean/ui/products?name=
	@GetMapping("/products")
	public String listProducts(
			@RequestParam("name")String name,
			Model model
			) {
		
		model.addAttribute("products",affableBeanService.listAllProducts(name));
	    currentCategoryName = name;	
	
		return "products";
		
	}
	
	@ModelAttribute("cartSize")
	public int cartSize() {
		
		return cartService.getMyCart().getCartItems().size();
	}
	
	// /affable-bean/ui/add-to-cart?id=2
	@GetMapping("/add-to-cart")
	public String addToCart(
			@RequestParam("id")long id
			) {
		
		ProductDto productDto = affableBeanService.getProductById(id);
		
		cartService.addToCart(productDto);
		
		return "redirect:/affable-bean/ui/products?name=" + currentCategoryName;
		
	}
	// /affable-bean/ui/cart-view
	@GetMapping("/cart-view")
	public String viewCart(Model model) {
		model.addAttribute("cartItems",
				cartService
				.getMyCart()
				.getCartItems());
		
		return "cart-view";
		
	}
	// /affable-bean/ui/increase-quantity?id=
	@GetMapping("/increase-quantity")
	public String increaseQuantity(
			@RequestParam("id")Long id) {
		
		cartService.increaseQuantity(id);
		
		return "redirect:/affable-bean/ui/cart-view";
	}
	
	// /affable-bean/ui/decrease-quantity?id=
	@GetMapping("/decrease-quantity")
	public String decreaseQuantity(
			@RequestParam("id")Long id
			) {
		
		cartService.decreaseQuantity(id);
		
		return "redirect:/affable-bean/ui/cart-view";
	}

	@ModelAttribute("itemSize")
	public int itemSize() {
		
		return cartService.getMyCart()
				.getCartItems()
				.stream()
				.map(CartItem::getQuantity)  //Stream<Integer>
				.mapToInt(Integer::intValue)  //IntStream
				.sum();
						
	}
	
	@ModelAttribute("totalCost")
	public double totalExpense() {
		
		return cartService.getMyCart()
			 .getCartItems()
			 .stream()
			 .map(item -> item.getQuantity() *  item.getPrice())
			 .mapToDouble(Double::doubleValue)
			 .sum();
		
	}
	// /affable-bean/ui/removed-cartItems?id=
	@GetMapping("/removed-cartItems")
	public String removeCartItem(@RequestParam("id")Long id) {
		
		cartService.removeCartItems(id);
		
		return "redirect:/affable-bean/ui/cart-view";
	}
	
	// affable-bean/ui/clear-cart
	@GetMapping("/clear-cart")
	public String clearCart() {
		
		cartService.clearCart();
		
		return "redirect:/affable-bean/ui/cart-view";
	}
	
	@GetMapping("/checkout-view")
	public String checkOutView() {
		
		return "checkout-view";
	}
	
	
	// /affable-bean/ui/checkout-view
	@PostMapping("/checkout-view")
	public String processCheckOut(
			@RequestParam("username")String username,
			@RequestParam("password")String password,
			@RequestParam("accountNumber")String accountNumber
			) {
		
		/*
		 * System.out.println("UserName:: " + username);
		 * System.out.println("Password:: " + password);
		 * System.out.println("AccountNumber:: " + accountNumber);
		 */
		
		String orderId =UUID.randomUUID().toString();
		affableBeanService.checkout(
				username, 
				password,
				accountNumber,
				orderId);
		
		
		return "redirect:/affable-bean/ui/order-info/" + orderId;
		
	}
	
	// /affable-bean/ui/order-info
	@GetMapping("/order-info/{orderId}")
	public String OrderStatusInfo(
			@PathVariable("orderId")String orderId,
			Model model) {
		
		OrderInfo orderInfo = orderInfoRepository.findByOrderId(orderId).orElse(null);
		
		if(Objects.isNull(orderInfo)) {
		
			model.addAttribute("orderId",orderId);
			
			return "order-loading";
		} 
		else if(orderInfo.getOrderStatus().equals(OrderStatus.ORDER_SUCCESS)) {
			
			model.addAttribute("orderId",orderInfo.getId());
			model.addAttribute("error",false);
			model.addAttribute("orderStatus",orderInfo.getMessage());
			
			return "success";
			
		}
		else if(orderInfo.getOrderStatus().equals(OrderStatus.ORDER_FAILURE)) {
			
			model.addAttribute("orderId",orderInfo.getId());
			model.addAttribute("error",true);
			model.addAttribute("orderStatus",orderInfo.getMessage());
			
			return "success";
		}
		else {
			model.addAttribute("orderId", orderInfo.getOrderId());
			model.addAttribute("orderStatus",orderInfo.getMessage());
		}
		
		return "success";
	}
	
	@Autowired
	private OrderInfoRepository orderInfoRepository;
	
	
}
