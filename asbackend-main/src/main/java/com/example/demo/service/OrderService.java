package com.example.demo.service;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.OrderItemDTO;
import com.example.demo.entity.*;
import com.example.demo.entity.enums.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final PaymentRepository paymentRepository;
	private final WalletRepository walletRepository;
	private final WalletTransactionRepository walletTransactionRepository;
	private final ReferralRepository referralRepository;
	private final UserProgressService userProgressService;
	private final AdvancedUserProgressService advancedUserProgressService;
	private final MLMCommissionService mlmCommissionService;

	@Transactional
	public OrderDTO createOrder(Long userId, List<OrderItemDTO> orderItems, String shippingAddress) {
		Users user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		BigDecimal subtotal = BigDecimal.ZERO;
		int itemCount = 0;
		for (OrderItemDTO itemDTO : orderItems) {
			Product product = productRepository.findById(itemDTO.getProductId())
					.orElseThrow(() -> new RuntimeException("Product not found: " + itemDTO.getProductId()));

			if (!product.getIsActive())
				throw new RuntimeException("Product is not active: " + product.getName());
			if (product.getStockQuantity() < itemDTO.getQuantity())
				throw new RuntimeException("Insufficient stock for product: " + product.getName());

			subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
			itemCount += itemDTO.getQuantity();
		}

		if (Boolean.TRUE.equals(user.getIsFirstOrder())) {
			if (orderItems.size() != 4 || itemCount != 4)
				throw new RuntimeException("First order must include 4 products with quantity 1 each");
			if (subtotal.compareTo(new BigDecimal("1000.00")) != 0)
				throw new RuntimeException("First order total must be exactly 1000.00");
		}

		Order order = new Order();
		order.setOrderNumber(generateOrderNumber());
		order.setUser(user);
		order.setStatus(OrderStatus.PENDING);
		order.setShippingAddress(shippingAddress);
		order.setSubtotal(subtotal);
		order.setTotalAmount(subtotal);
		orderRepository.save(order);

		for (OrderItemDTO itemDTO : orderItems) {
			Product product = productRepository.findById(itemDTO.getProductId()).get();
			OrderItem orderItem = new OrderItem();
			orderItem.setOrder(order);
			orderItem.setProduct(product);
			orderItem.setQuantity(itemDTO.getQuantity());
			orderItem.setUnitPrice(product.getPrice());
			orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
			orderItemRepository.save(orderItem);

			product.reduceStock(itemDTO.getQuantity());
			productRepository.save(product);
		}

		if (Boolean.TRUE.equals(user.getIsFirstOrder())) {
			user.setIsFirstOrder(false);
			if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty())
				user.setReferenceCode(generateReferenceCode());
			userRepository.save(user);

			// NOTE: processReferralRewards is now called AFTER payment verification in RazorpayService
			// This ensures referrals are only counted after the user has actually paid
			
			// Handle tier/level initialization before checking progress
			try {
				userProgressService.checkLevelProgress(user);
			} catch (Exception e) {
				System.err.println("⚠️ Warning: Could not check level progress for user " + user.getEmail() + ": " + e.getMessage());
				System.err.println("This is likely due to missing tier/level initialization. Order creation will continue.");
			}
		}

		return convertToDTO(order);
	}

	// NOTE: This method is no longer used here. 
	// Referral rewards are now processed AFTER payment verification in RazorpayService
	// to ensure referrals are only counted after the user has actually paid.
	// Keeping this method for reference but it's not called from OrderService anymore.
	@Deprecated
	private void processReferralRewards(Users user, Order order) {
		if (user.getReferredByUser() != null) {
			Users referrer = user.getReferredByUser();
			if (Boolean.TRUE.equals(referrer.getIsFirstOrder()))
				return;

			// 🎯 Enhanced MLM Commission System
			try {
				mlmCommissionService.calculateAndDistributeCommissions(user, order);
				System.out.println("✅ MLM commissions calculated and distributed for user: " + user.getEmail());
			} catch (Exception e) {
				System.err.println("❌ Error calculating MLM commissions: " + e.getMessage());
				e.printStackTrace();
				// DO NOT fallback to legacy system - fix the MLM system instead
				System.err.println("🚨 MLM commission system failed - please check configuration");
				throw new RuntimeException("MLM commission calculation failed: " + e.getMessage(), e);
			}

			// Update referral count and progress
			referrer.setReferralCount(referrer.getReferralCount() + 1);
			userRepository.save(referrer);
			// Prefer robust progression across all tiers
			try {
				advancedUserProgressService.checkAndUpdateUserProgress(referrer);
			} catch (Exception ex) {
				// Fallback to legacy single-tier progression if needed
				userProgressService.checkLevelProgress(referrer);
			}
		}
	}
	
	/**
	 * Legacy referral bonus system (fallback)
	 */
	private void processLegacyReferralBonus(Users user, Users referrer) {
		try {
			Wallet wallet = walletRepository.findByUser(referrer)
					.orElseThrow(() -> new RuntimeException("Wallet not found for referrer"));

			WalletTransaction txn = new WalletTransaction();
			txn.setWallet(wallet);
			txn.setAmount(BigDecimal.valueOf(100)); // Updated to match MLM commission amount
			txn.setType(TransactionType.REFERRAL_BONUS);
			txn.setStatus(TransactionStatus.PENDING);
			txn.setRemark("Legacy referral bonus for user's first purchase: " + user.getPhoneNumber());
			txn.setMetaFromUserId(user.getUserId());
			walletTransactionRepository.save(txn);

			Referral referral = new Referral();
			referral.setReferrerPhoneNumber(referrer.getPhoneNumber());
			referral.setBonusAmount(BigDecimal.valueOf(100)); // Updated to match MLM commission amount
			referralRepository.save(referral);
			
			System.out.println("✅ Legacy referral bonus processed for referrer: " + referrer.getEmail());
		} catch (Exception e) {
			System.err.println("❌ Error processing legacy referral bonus: " + e.getMessage());
		}
	}

	@Transactional
	public Payment processPayment(Long orderId, String paymentMethod) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));

		if (order.getStatus() != OrderStatus.PENDING) {
			throw new RuntimeException("Order is not in pending status");
		}

		// 1️⃣ Create payment
		Payment payment = new Payment();
		payment.setOrder(order);
		payment.setUser(order.getUser());
		payment.setPaymentMethod(com.example.demo.entity.enums.PaymentMethod.valueOf(paymentMethod.toUpperCase()));
		payment.setAmount(order.getTotalAmount());
		payment.setStatus("SUCCESS");
		paymentRepository.save(payment);

		// 2️⃣ Update order status
		order.setStatus(OrderStatus.CONFIRMED);
		orderRepository.save(order);

		// 3️⃣ Credit admin wallet
		Wallet adminWallet = walletRepository.findAdminWallet()
				.orElseThrow(() -> new RuntimeException("Admin wallet not found"));

		adminWallet.setWalletBalance(adminWallet.getWalletBalance().add(order.getTotalAmount()));
		walletRepository.save(adminWallet);

		// 4️⃣ Record wallet transaction for admin
		WalletTransaction txn = new WalletTransaction();
		txn.setWallet(adminWallet);
		txn.setAmount(order.getTotalAmount());
		txn.setType(TransactionType.ORDER_PAYMENT);
		txn.setStatus(TransactionStatus.SUCCESS);
		txn.setRemark("Payment received for order: " + order.getOrderNumber());
		walletTransactionRepository.save(txn);

		return payment;
	}

	public OrderDTO getOrderById(Long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
		return convertToDTO(order);
	}

	public List<OrderDTO> getOrdersByUserId(Long userId) {
		return orderRepository.findByUser_UserId(userId).stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	public List<OrderDTO> getAllOrders() {
		return orderRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	private String generateReferenceCode() {
		String code;
		do {
			code = "REF" + (100000 + new Random().nextInt(900000));
		} while (userRepository.findByReferenceCode(code).isPresent());
		return code;
	}

	private String generateOrderNumber() {
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		return "ORD-" + timestamp + "-" + random;
	}

	private OrderDTO convertToDTO(Order order) {
		OrderDTO dto = new OrderDTO();
		dto.setOrderId(order.getId());
		dto.setOrderNumber(order.getOrderNumber());
		dto.setUserId(order.getUser().getUserId());
		dto.setSubtotal(order.getSubtotal());
		dto.setTotalAmount(order.getTotalAmount());
		dto.setShippingAddress(order.getShippingAddress());
		dto.setItems(order.getOrderItems().stream().map(item -> {
			OrderItemDTO itemDTO = new OrderItemDTO();
			itemDTO.setProductId(item.getProduct().getId());
			itemDTO.setQuantity(item.getQuantity());
			return itemDTO;
		}).collect(Collectors.toList()));
		return dto;
	}
}
