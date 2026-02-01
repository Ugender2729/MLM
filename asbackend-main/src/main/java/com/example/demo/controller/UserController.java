package com.example.demo.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.RefreshTokenRequest;
import com.example.demo.dto.UserProgressDTO;
import com.example.demo.dto.UserSummaryDTO;
import com.example.demo.entity.Users;
import com.example.demo.entity.Tier;
import com.example.demo.entity.Level;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.Order;
import com.example.demo.entity.ActivityLog;
import com.example.demo.entity.UserReward;
import com.example.demo.entity.Payment;
import com.example.demo.entity.WithdrawalRequest;
import com.example.demo.entity.ReferralNetwork;
import com.example.demo.entity.Referral;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.ActivityLogRepository;
import com.example.demo.repository.UserRewardRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.WithdrawalRequestRepository;
import com.example.demo.repository.ReferralNetworkRepository;
import com.example.demo.repository.ReferralRepository;
import com.example.demo.service.ForgotPasswordService;
import com.example.demo.service.LoginService;
import com.example.demo.service.UserProgressService;
import com.example.demo.service.UserRegistrationService;
import com.example.demo.service.UserService;
import com.example.demo.service.ActivityLogService;
import com.example.demo.util.JwtService;
import com.example.demo.entity.enums.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.sql.Timestamp;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://localhost:8080", "http://localhost:8081", "http://localhost:8082", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@Tag(name = "User Management", description = "APIs for user registration, authentication, and profile management")
public class UserController {

	@Autowired
	private UserRegistrationService registrationService;
	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private TierRepository tierRepository;
	@Autowired
	private LevelRepository levelRepository;
	@Autowired
	private WalletRepository walletRepository;
	@Autowired
	private WalletTransactionRepository walletTransactionRepository;
	@Autowired
	private ActivityLogRepository activityLogRepository;
	@Autowired
	private UserRewardRepository userRewardRepository;
	@Autowired
	private OrderRepository orderRepository;
	@Autowired
	private PaymentRepository paymentRepository;
	@Autowired
	private WithdrawalRequestRepository withdrawalRequestRepository;
	@Autowired
	private ReferralNetworkRepository referralNetworkRepository;
	@Autowired
	private ReferralRepository referralRepository;

	@Autowired
	private LoginService loginService;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private ForgotPasswordService passwordService;

	@Autowired
	private UserProgressService progressService;

	@Autowired
	private ActivityLogService activityLogService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private com.example.demo.service.MLMCommissionService mlmCommissionService;

	@Operation(summary = "Register User", description = "Register a new user and send OTP for verification. User is not saved until OTP is verified.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Registration successful, OTP sent", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"message\": \"OTP sent to email successfully\"}"))),
			@ApiResponse(responseCode = "400", description = "Invalid request data"),
			@ApiResponse(responseCode = "409", description = "User already exists") })
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
		try {
			Users user = new Users();
			user.setName(request.getName());
			user.setEmail(request.getEmail());
			user.setPhoneNumber(request.getPhoneNumber());
			user.setPassword(request.getPassword());

			if (request.getReferredByCode() != null) {
				user.setReferredByCode(request.getReferredByCode());
			}

			String message = registrationService.registerOrSendOtp(user);
			return ResponseEntity.ok(Collections.singletonMap("message", message));
		} catch (IllegalArgumentException e) {
			System.err.println("❌ Validation error in registerUser: " + e.getMessage());
			return ResponseEntity.badRequest()
				.body(Collections.singletonMap("error", e.getMessage()));
		} catch (RuntimeException e) {
			System.err.println("❌ Runtime error in registerUser: " + e.getMessage());
			return ResponseEntity.status(409) // 409 Conflict
				.body(Collections.singletonMap("error", e.getMessage()));
		} catch (Exception e) {
			System.err.println("❌ Unexpected error in registerUser: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.status(500)
				.body(Collections.singletonMap("error", "Registration failed. Please try again."));
		}
	}

	@Operation(summary = "Verify OTP", description = "Verify the OTP sent to user's email and complete user registration")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OTP verified successfully, user registered", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"message\": \"OTP verified successfully. User registered.\", \"userId\": 1, \"name\": \"John Doe\", \"email\": \"john@example.com\"}"))),
			@ApiResponse(responseCode = "400", description = "Invalid OTP or user not found") })
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
		String email = request.get("email");
		String otp = request.get("otp");

		if (email == null || otp == null) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Email and OTP are required"));
		}

		try {
			Users verifiedUser = registrationService.verifyOtpAndRegister(email, otp);

		if (verifiedUser != null) {
			Map<String, Object> response = new HashMap<>();
			response.put("message", "OTP verified successfully. User registered.");
			response.put("userId", verifiedUser.getUserId());
			response.put("name", verifiedUser.getName());
			response.put("email", verifiedUser.getEmail());
			response.put("phoneNumber", verifiedUser.getPhoneNumber());
			response.put("status", verifiedUser.getStatus());
			response.put("walletBalance",
					verifiedUser.getWallet() != null ? verifiedUser.getWallet().getWalletBalance() : 0);
			response.put("referralCount", verifiedUser.getReferralCount());
			return ResponseEntity.ok(response);
		} else {
			return ResponseEntity.badRequest()
					.body(Collections.singletonMap("error", "Invalid OTP or user not found."));
		}
		} catch (Exception e) {
			System.err.println("Error in verifyOtp: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest()
					.body(Collections.singletonMap("error", "Invalid OTP or user not found."));
		}
	}

	@Operation(summary = "Resend OTP", description = "Resend OTP to user's email for verification")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OTP resent successfully"),
			@ApiResponse(responseCode = "404", description = "User not found") })
	@PostMapping("/resend-otp")
	public ResponseEntity<?> resendOtp(@RequestBody Map<String, String> request) {
		String email = request.get("email");
		
		if (email == null || email.trim().isEmpty()) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Email is required"));
		}

		try {
			registrationService.sendOtp(email);
			return ResponseEntity.ok(Collections.singletonMap("message", "OTP resent successfully"));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to resend OTP"));
		}
	}

	@Operation(summary = "Get OTP for Testing", description = "Get the current OTP for an email (for testing only)")
	@GetMapping("/get-otp/{email}")
	public ResponseEntity<?> getOtpForTesting(@PathVariable String email) {
		try {
			System.out.println("🔍 OTP endpoint called for email: " + email);
			String otp = registrationService.getOtpForTesting(email);
			System.out.println("🔍 OTP retrieved: " + otp);
			if (otp != null) {
				return ResponseEntity.ok(Collections.singletonMap("otp", otp));
			} else {
				return ResponseEntity.ok(Collections.singletonMap("message", "No OTP found for this email"));
			}
		} catch (Exception e) {
			System.err.println("❌ OTP endpoint error: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get OTP: " + e.getMessage()));
		}
	}

	@Operation(summary = "Test OTP Endpoint", description = "Simple test endpoint to verify OTP functionality")
	@GetMapping("/test-otp")
	public ResponseEntity<?> testOtpEndpoint() {
		try {
			System.out.println("🔍 Test OTP endpoint called");
			return ResponseEntity.ok(Collections.singletonMap("message", "OTP endpoint is working!"));
		} catch (Exception e) {
			System.err.println("❌ Test OTP endpoint error: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Test OTP endpoint failed: " + e.getMessage()));
		}
	}

	@Operation(summary = "Create User Directly for Testing", description = "Create a user directly without OTP verification (for testing only)")
	@PostMapping("/create-user-direct")
	public ResponseEntity<?> createUserDirect(@RequestBody RegisterRequest user) {
		try {
			System.out.println("🔍 Creating user directly: " + user.getEmail());
			Users newUser = registrationService.createUserDirectly(user);
			Map<String, Object> response = new HashMap<>();
			response.put("message", "User created directly");
			response.put("userId", newUser.getUserId());
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Direct user creation error: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to create user: " + e.getMessage()));
		}
	}

	@Operation(summary = "Create Test User", description = "Create a test user with minimal data")
	@PostMapping("/create-test-user")
	public ResponseEntity<?> createTestUser(@RequestParam String email, @RequestParam String name, @RequestParam(required = false) String referralCode) {
		try {
			System.out.println("🔍 Creating test user: " + email);
			
			// Check if user already exists
			Optional<Users> existing = userRepository.findByEmail(email);
			if (existing.isPresent()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User already exists"));
			}

			// Create new user
			Users newUser = new Users();
			newUser.setName(name);
			newUser.setEmail(email);
			newUser.setPassword("testpass123");
			newUser.setPhoneNumber("+1987654321");
			newUser.setReferredByCode(referralCode);
			newUser.setIsFirstOrder(true);
			newUser.setHasPaidActivation(false);
			newUser.setReferralCount(0);

			// Set default tier and level
			Tier defaultTier = tierRepository.findByName("BRONZE")
				.orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
			Level defaultLevel = levelRepository.findByTierAndLevelNumber(defaultTier, 1)
				.orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));

			newUser.setTier(defaultTier);
			newUser.setLevel(defaultLevel);

			// Handle referral code
			if (referralCode != null && !referralCode.isEmpty()) {
				Users referrer = userRepository.findByReferenceCode(referralCode)
					.orElseThrow(() -> new RuntimeException("Invalid referral code"));
				newUser.setReferredByUser(referrer);
			}

			// Save user
			newUser = userRepository.save(newUser);

			// Create wallet
			Wallet wallet = new Wallet();
			wallet.setUser(newUser);
			wallet.setWalletBalance(BigDecimal.ZERO);
			walletRepository.save(wallet);

			Map<String, Object> response = new HashMap<>();
			response.put("message", "Test user created successfully");
			response.put("userId", newUser.getUserId());
			response.put("email", newUser.getEmail());
			response.put("referralCode", newUser.getReferenceCode());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Test user creation error: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to create test user: " + e.getMessage()));
		}
	}

	@Operation(summary = "Create Simple User", description = "Create a simple user for testing")
	@GetMapping("/create-simple-user")
	public ResponseEntity<?> createSimpleUser(@RequestParam String email, @RequestParam String name) {
		try {
			System.out.println("🔍 Creating simple user: " + email);
			
			// Check if user already exists
			Optional<Users> existing = userRepository.findByEmail(email);
			if (existing.isPresent()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User already exists"));
			}

			// Create new user
			Users newUser = new Users();
			newUser.setName(name);
			newUser.setEmail(email);
			newUser.setPassword("testpass123");
			newUser.setPhoneNumber("+1987654321");
			newUser.setIsFirstOrder(true);
			newUser.setHasPaidActivation(false);
			newUser.setReferralCount(0);

			// Set default tier and level
			Tier defaultTier = tierRepository.findByName("BRONZE")
				.orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
			Level defaultLevel = levelRepository.findByTierAndLevelNumber(defaultTier, 1)
				.orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));

			newUser.setTier(defaultTier);
			newUser.setLevel(defaultLevel);

			// Save user
			newUser = userRepository.save(newUser);

			// Create wallet
			Wallet wallet = new Wallet();
			wallet.setUser(newUser);
			wallet.setWalletBalance(BigDecimal.ZERO);
			walletRepository.save(wallet);

			Map<String, Object> response = new HashMap<>();
			response.put("message", "Simple user created successfully");
			response.put("userId", newUser.getUserId());
			response.put("email", newUser.getEmail());
			response.put("referralCode", newUser.getReferenceCode());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Simple user creation error: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to create simple user: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get Pending Users for Testing", description = "Get all pending users (for testing only)")
	@GetMapping("/get-pending-users")
	public ResponseEntity<?> getPendingUsersForTesting() {
		try {
			Map<String, Object> pendingUsers = registrationService.getPendingUsersForTesting();
			return ResponseEntity.ok(pendingUsers);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get pending users: " + e.getMessage()));
		}
	}

	@Operation(summary = "Test Database Tables", description = "Test if new database tables exist (for testing only)")
	@GetMapping("/test-db-tables")
	public ResponseEntity<?> testDatabaseTables() {
		try {
			Map<String, Object> result = registrationService.testDatabaseTables();
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Database test failed: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get All OTPs for Email", description = "Get all OTPs for an email (for testing only)")
	@GetMapping("/get-all-otps/{email}")
	public ResponseEntity<?> getAllOtpsForEmail(@PathVariable String email) {
		try {
			Map<String, Object> result = registrationService.getAllOtpsForEmail(email);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get OTPs: " + e.getMessage()));
		}
	}

	@Operation(summary = "Test OTP Repository Method", description = "Test the OTP repository method directly (for testing only)")
	@GetMapping("/test-otp-repo/{email}/{otp}")
	public ResponseEntity<?> testOtpRepository(@PathVariable String email, @PathVariable String otp) {
		try {
			Map<String, Object> result = registrationService.testOtpRepository(email, otp);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Repository test failed: " + e.getMessage()));
		}
	}

	@Operation(summary = "Refresh User Status", description = "Get updated user status and data")
	@GetMapping("/refresh-status/{userId}")
	public ResponseEntity<?> refreshUserStatus(@PathVariable Long userId) {
		try {
			System.out.println("🔄 Refreshing user status for: " + userId);
			
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOpt.get();
			
			Map<String, Object> response = new HashMap<>();
			response.put("userId", user.getUserId());
			response.put("email", user.getEmail());
			response.put("name", user.getName());
			response.put("hasPaidActivation", user.getHasPaidActivation());
			response.put("isFirstOrder", user.getIsFirstOrder());
			response.put("referralCode", user.getReferenceCode());
			// Use actual referral count instead of database field for consistency
			int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
			response.put("referralCount", actualReferralCount);
			response.put("walletBalance", user.getWallet() != null ? user.getWallet().getWalletBalance() : 0);
			response.put("status", user.getStatus());
			response.put("role", user.getRole().toString());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Error refreshing user status: " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to refresh user status: " + e.getMessage()));
		}
	}

	@Operation(summary = "Reset User Activation Status", description = "Reset user activation status for testing purposes")
	@PostMapping("/reset-activation/{userId}")
	public ResponseEntity<?> resetUserActivation(@PathVariable Long userId) {
		try {
			System.out.println("🔄 Resetting activation status for user: " + userId);
			
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOpt.get();
			
			// Reset activation status
			user.setHasPaidActivation(false);
			user.setIsFirstOrder(true);
			user.setReferenceCode(null);
			userRepository.save(user);
			
			System.out.println("✅ User activation status reset for: " + user.getEmail());
			
			Map<String, Object> response = new HashMap<>();
			response.put("message", "User activation status reset successfully");
			response.put("userId", user.getUserId());
			response.put("email", user.getEmail());
			response.put("hasPaidActivation", false);
			response.put("isFirstOrder", true);
			response.put("referralCode", null);
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Error resetting user activation: " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to reset user activation: " + e.getMessage()));
		}
	}

	@Operation(summary = "Delete User", description = "Delete user from database (Admin only)")
	@DeleteMapping("/{userId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> deleteUser(@PathVariable Long userId, @AuthenticationPrincipal Users currentUser) {
		try {
			System.out.println("🗑️ Deleting user: " + userId);
			
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOpt.get();
			String userEmail = user.getEmail();
			
			// Delete related data first
			// Delete wallet transactions
			List<WalletTransaction> transactions = walletTransactionRepository.findAll()
				.stream()
				.filter(t -> t.getWallet() != null && t.getWallet().getUser() != null && 
					t.getWallet().getUser().getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (WalletTransaction transaction : transactions) {
				walletTransactionRepository.delete(transaction);
			}
			
			// Delete wallet
			Optional<Wallet> walletOpt = walletRepository.findByUser(user);
			if (walletOpt.isPresent()) {
				walletRepository.delete(walletOpt.get());
			}
			
			// Delete activity logs
			List<ActivityLog> activityLogs = activityLogRepository.findAll()
				.stream()
				.filter(log -> log.getUserId() != null && log.getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (ActivityLog log : activityLogs) {
				activityLogRepository.delete(log);
			}
			
			// Delete user rewards
			List<UserReward> userRewards = userRewardRepository.findAll()
				.stream()
				.filter(reward -> reward.getUser() != null && reward.getUser().getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (UserReward reward : userRewards) {
				userRewardRepository.delete(reward);
			}
			
			// Delete user orders
			List<Order> userOrders = orderRepository.findAll()
				.stream()
				.filter(order -> order.getUser() != null && order.getUser().getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (Order order : userOrders) {
				orderRepository.delete(order);
			}
			
			// Delete user payments
			List<Payment> userPayments = paymentRepository.findAll()
				.stream()
				.filter(payment -> payment.getUser() != null && payment.getUser().getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (Payment payment : userPayments) {
				paymentRepository.delete(payment);
			}
			
			// Delete user withdrawal requests
			List<WithdrawalRequest> userWithdrawals = withdrawalRequestRepository.findAll()
				.stream()
				.filter(withdrawal -> withdrawal.getUser() != null && withdrawal.getUser().getUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (WithdrawalRequest withdrawal : userWithdrawals) {
				withdrawalRequestRepository.delete(withdrawal);
			}
			
			// Delete referral network records (both as referrer and referred)
			List<ReferralNetwork> referralNetworks = referralNetworkRepository.findAll()
				.stream()
				.filter(network -> network.getReferrerUserId().equals(userId) || network.getReferredUserId().equals(userId))
				.collect(Collectors.toList());
			
			for (ReferralNetwork network : referralNetworks) {
				referralNetworkRepository.delete(network);
			}
			
			// Update referrer's referral count before deleting the user
			if (user.getReferredByUser() != null) {
				Users referrer = user.getReferredByUser();
				// Recalculate actual referral count after this deletion
				int actualReferralCount = referrer.getReferredUsers() != null ? 
					referrer.getReferredUsers().size() - 1 : 0; // -1 because we're about to delete this user
				referrer.setReferralCount(Math.max(0, actualReferralCount));
				userRepository.save(referrer);
				System.out.println("✅ Updated referrer " + referrer.getEmail() + " referral count to " + actualReferralCount);
			}
			
			// Finally delete the user
			userRepository.delete(user);
			
			System.out.println("✅ User deleted successfully: " + userEmail);
			
			Map<String, Object> response = new HashMap<>();
			response.put("message", "User deleted successfully");
			response.put("deletedUserId", userId);
			response.put("deletedEmail", userEmail);
			response.put("deletedBy", currentUser != null ? currentUser.getEmail() : "System");
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("❌ Error deleting user: " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to delete user: " + e.getMessage()));
		}
	}


	@Operation(summary = "User Login", description = "Authenticate user with email and password. Returns JWT token for authenticated requests.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Login successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"token\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"userId\": 1, \"name\": \"John Doe\", \"email\": \"john@example.com\"}"))),
			@ApiResponse(responseCode = "401", description = "Invalid credentials"),
			@ApiResponse(responseCode = "403", description = "User not verified"),
			@ApiResponse(responseCode = "404", description = "User not found") })
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request) {
		try {
			Optional<Users> optionalUser = loginService.findByEmail(request.getEmail());
			if (!optionalUser.isPresent()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}


			Users user = optionalUser.get();

		// Check user status and provide specific error messages
		if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
			String errorMessage;
			if ("SUSPENDED".equalsIgnoreCase(user.getStatus())) {
				errorMessage = "Your account has been suspended. Please contact support for assistance.";
			} else if ("PENDING".equalsIgnoreCase(user.getStatus())) {
				errorMessage = "User is not verified. Please complete OTP verification.";
			} else {
				errorMessage = "Account is inactive. Status: " + user.getStatus();
			}
			
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("error", errorMessage);
			errorResponse.put("status", user.getStatus());
			
			System.out.println("🚫 Login blocked for user " + user.getEmail() + " - Status: " + user.getStatus());
			return ResponseEntity.status(403).body(errorResponse);
		}

			Map<String, String> tokens = loginService.login(request.getEmail(), request.getPassword());

			Map<String, Object> response = new HashMap<>();
			response.put("token", tokens.get("accessToken")); // Keep backward compatibility
			response.put("accessToken", tokens.get("accessToken"));
			response.put("refreshToken", tokens.get("refreshToken"));
			response.put("userId", user.getUserId());
			response.put("name", user.getName());
			response.put("email", user.getEmail());
			response.put("phoneNumber", user.getPhoneNumber());
			response.put("status", user.getStatus());
			response.put("refer", user.getReferenceCode());
			response.put("role", user.getRole().toString());
			response.put("walletBalance", user.getWallet() != null ? user.getWallet().getWalletBalance() : 0);
			// Use actual referral count instead of database field for consistency
			int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
			response.put("referralCount", actualReferralCount);
			response.put("hasPaidActivation", user.getHasPaidActivation());
			response.put("isFirstOrder", user.getIsFirstOrder());

			return ResponseEntity.ok(response);

		} catch (RuntimeException e) {
			return ResponseEntity.status(401).body(Collections.singletonMap("error", e.getMessage()));
		}
	}

	@Operation(
		summary = "Refresh Token", 
		description = "Refresh access token using refresh token"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Tokens refreshed successfully", 
			content = @Content(mediaType = "application/json", 
				examples = @ExampleObject(value = "{\"accessToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"refreshToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\"}"))),
		@ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
	})
	@GetMapping("/token-status")
	public ResponseEntity<?> checkTokenStatus(@RequestHeader(value = "Authorization", required = false) String authHeader) {
		try {
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				return ResponseEntity.ok(Map.of(
					"status", "no_token",
					"message", "No token provided"
				));
			}
			
			String token = authHeader.replace("Bearer ", "");
			Map<String, Object> claims = jwtService.decodeToken(token);
			
			return ResponseEntity.ok(Map.of(
				"status", "valid",
				"message", "Token is valid",
				"user", claims
			));
			
		} catch (Exception e) {
			return ResponseEntity.ok(Map.of(
				"status", "invalid",
				"message", "Token is invalid or expired: " + e.getMessage(),
				"requiresRefresh", e.getMessage().contains("expired")
			));
		}
	}

	@PostMapping("/refresh-token")
	public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
		try {
			System.out.println("🔄 Refreshing token...");
			
			if (request.getRefreshToken() == null || request.getRefreshToken().trim().isEmpty()) {
				System.err.println("❌ Refresh token is missing or empty");
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Refresh token is required"));
			}

			Map<String, String> tokens = loginService.refreshTokens(request.getRefreshToken());
			System.out.println("✅ Tokens refreshed successfully");
			
			// Get user info to include in response
			String email = jwtService.getEmailFromToken(tokens.get("accessToken"));
			Optional<Users> userOpt = userRepository.findByEmail(email);
			
			if (userOpt.isPresent()) {
				Users user = userOpt.get();
				Map<String, Object> response = new HashMap<>();
				response.put("accessToken", tokens.get("accessToken"));
				response.put("refreshToken", tokens.get("refreshToken"));
				response.put("token", tokens.get("accessToken")); // Backward compatibility
				response.put("userId", user.getUserId());
				response.put("name", user.getName());
				response.put("email", user.getEmail());
				response.put("role", user.getRole().toString());
				response.put("message", "Tokens refreshed successfully");
				return ResponseEntity.ok(response);
			} else {
				// Return just the tokens if user not found
				return ResponseEntity.ok(tokens);
			}
			
		} catch (RuntimeException e) {
			System.err.println("❌ Token refresh failed: " + e.getMessage());
			return ResponseEntity.status(401).body(Collections.singletonMap("error", "Token refresh failed: " + e.getMessage()));
		} catch (Exception e) {
			System.err.println("❌ Unexpected error during token refresh: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.status(500).body(Collections.singletonMap("error", "Internal server error during token refresh"));
		}
	}

	// -------------------------------
	// DECODE TOKEN → USER / ADMIN
	// -------------------------------
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	@GetMapping("/decode")
	public ResponseEntity<?> decodeToken(@RequestHeader("Authorization") String authHeader) {
		try {
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				return ResponseEntity.badRequest().body(Map.of("error", "Invalid authorization header"));
			}
			
			String token = authHeader.replace("Bearer ", "");
			System.out.println("🔍 Decoding token for user...");
			
			Map<String, Object> response = jwtService.decodeToken(token);
			System.out.println("✅ Token decoded successfully for user: " + response.get("email"));
			
			// Fetch full user data from database to get createdAt
			Long userId = Long.valueOf(response.get("id").toString());
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isPresent()) {
				Users user = userOpt.get();
				response.put("createdAt", user.getCreatedAt());
				response.put("updatedAt", user.getUpdatedAt());
				response.put("tier", user.getTier() != null ? user.getTier().getName() : null);
				response.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : null);
				response.put("walletBalance", user.getWallet() != null ? user.getWallet().getWalletBalance() : 0);
				response.put("hasPaidActivation", user.getHasPaidActivation());
				response.put("isFirstOrder", user.getIsFirstOrder());
			}
			
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			System.err.println("❌ Invalid token: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Invalid token: " + e.getMessage()));
		} catch (Exception e) {
			System.err.println("❌ Token decode error: " + e.getMessage());
			return ResponseEntity.status(500).body(Map.of("error", "Token decode failed: " + e.getMessage()));
		}
	}

	// ✅ Forgot password → send OTP
	@PostMapping("/forgot-password")
	public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
		String email = request.get("email");
		if (email == null || email.isEmpty()) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Email is required"));
		}

		try {
			String message = passwordService.sendForgotPasswordOtp(email);
			return ResponseEntity.ok(Collections.singletonMap("message", message));
		} catch (RuntimeException e) {
			return ResponseEntity.status(404).body(Collections.singletonMap("error", e.getMessage()));
		}
	}

	// ✅ Reset password
	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
		String email = request.get("email");
		String otp = request.get("otp");
		String newPassword = request.get("newPassword");

		if (email == null || otp == null || newPassword == null) {
			return ResponseEntity.badRequest()
					.body(Collections.singletonMap("error", "Email, OTP and newPassword are required"));
		}

		try {
			String message = passwordService.resetPassword(email, otp, newPassword);
			return ResponseEntity.ok(Collections.singletonMap("message", message));
		} catch (RuntimeException e) {
			return ResponseEntity.status(400).body(Collections.singletonMap("error", e.getMessage()));
		}
	}

	// -------------------------------
	// USER PROGRESS → USER
	// -------------------------------
	@PreAuthorize("hasRole('USER')")
	@GetMapping("/progress/{userId}")
	public ResponseEntity<UserProgressDTO> getUserProgress(@PathVariable Long userId) {
		Users user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
		UserProgressDTO progress = progressService.getUserProgress(user);
		return ResponseEntity.ok(progress);
	}

	@Operation(
		summary = "Check User Payment Status", 
		description = "Check if user has completed activation payment"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Payment status retrieved successfully", 
			content = @Content(mediaType = "application/json", 
				examples = @ExampleObject(value = "{\"hasPaidActivation\": true, \"isFirstOrder\": false}"))),
		@ApiResponse(responseCode = "404", description = "User not found")
	})
	@GetMapping("/payment-status/{userId}")
	public ResponseEntity<?> getUserPaymentStatus(@PathVariable Long userId) {
		try {
			Users user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found"));
			
			Map<String, Object> response = new HashMap<>();
			response.put("hasPaidActivation", user.getHasPaidActivation());
			response.put("isFirstOrder", user.getIsFirstOrder());
			response.put("userId", user.getUserId());
			response.put("email", user.getEmail());
			
			return ResponseEntity.ok(response);
		} catch (RuntimeException e) {
			return ResponseEntity.status(404).body(Collections.singletonMap("error", e.getMessage()));
		}
	}

	// -------------------------------
	// FILTERED USERS → ADMIN ONLY
	// -------------------------------
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/summary")
	public ResponseEntity<?> getFilteredUsers(@AuthenticationPrincipal Users currentUser,
			@RequestParam(required = false) String status, @RequestParam(required = false) String tier,
			@RequestParam(required = false) String level, @RequestParam(required = false) String search,
			@RequestParam(required = false, defaultValue = "name") String sortBy,
			@RequestParam(required = false, defaultValue = "asc") String direction) {
		List<UserSummaryDTO> summaries = userService.fetchFilteredUsers(currentUser, status, tier, level, search,
				sortBy, direction);
		return ResponseEntity.ok(summaries);
	}

	@Operation(summary = "Get approved wallet balance", description = "Get user's approved wallet balance (excluding pending transactions)")
	@GetMapping("/approved-balance")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Map<String, Object>> getApprovedWalletBalance(
			@AuthenticationPrincipal Users currentUser,
			HttpServletRequest httpRequest) {
		try {
			// Manual user extraction from JWT token as fallback
			Users authenticatedUser = currentUser;
			if (authenticatedUser == null) {
				System.err.println("❌ Authentication failed: currentUser is null");
				System.err.println("❌ Request headers: " + httpRequest.getHeader("Authorization"));
				System.err.println("❌ Request path: " + httpRequest.getRequestURI());
				
				// Try to extract user manually from JWT token
				String authHeader = httpRequest.getHeader("Authorization");
				if (authHeader != null && authHeader.startsWith("Bearer ")) {
					String token = authHeader.substring(7);
					try {
						Map<String, Object> claims = jwtService.decodeToken(token);
						String email = (String) claims.get("email");
						if (email != null) {
							Optional<Users> userOpt = userRepository.findByEmail(email);
							if (userOpt.isPresent()) {
								authenticatedUser = userOpt.get();
								System.out.println("✅ Manually extracted user from JWT: " + authenticatedUser.getEmail());
							}
						}
					} catch (Exception e) {
						System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
					}
				}
				
				if (authenticatedUser == null) {
					return ResponseEntity.badRequest()
							.body(Map.of("error", "Authentication failed: Unable to extract user from token"));
				}
			}
			
			// Make authenticatedUser final for use in streams
			final Users finalAuthenticatedUser = authenticatedUser;
			
			System.out.println("💰 Fetching approved wallet balance for user: " + authenticatedUser.getEmail());
			
			// Get user's wallet
			Optional<Wallet> walletOpt = walletRepository.findByUser(authenticatedUser);
			if (walletOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Map.of("error", "User wallet not found"));
			}
			
			Wallet wallet = walletOpt.get();
			
			// Calculate approved balance from both WalletTransactions AND approved ReferralNetwork records
			// First, get approved wallet transactions
			List<WalletTransaction> approvedTransactions = walletTransactionRepository.findAll().stream()
				.filter(t -> t.getWallet() != null && t.getWallet().equals(wallet))
				.filter(t -> TransactionStatus.SUCCESS.equals(t.getStatus()))
				.filter(t -> t.getType() == TransactionType.DEPOSIT || 
						   t.getType() == TransactionType.REFERRAL_BONUS ||
						   t.getType() == TransactionType.COMMISSION ||
						   t.getType() == TransactionType.WITHDRAW ||
						   t.getType() == TransactionType.ORDER_PAYMENT)
				.toList();
			
			// Also get approved commissions from ReferralNetwork (these might not be in WalletTransaction yet)
			List<com.example.demo.entity.ReferralNetwork> approvedCommissions = referralNetworkRepository.findAll().stream()
				.filter(rn -> rn.getReferrerUserId().equals(finalAuthenticatedUser.getUserId()))
				.filter(rn -> rn.getCommissionStatus() == com.example.demo.entity.ReferralNetwork.CommissionStatus.PAID)
				.toList();
			
			BigDecimal approvedBalance = BigDecimal.ZERO;
			BigDecimal totalEarnings = BigDecimal.ZERO;
			BigDecimal totalWithdrawals = BigDecimal.ZERO;
			
			// Process wallet transactions
			for (WalletTransaction transaction : approvedTransactions) {
				System.out.println("🔍 DEBUG: Processing transaction - Type: " + transaction.getType() + 
					", Amount: " + transaction.getAmount() + ", Status: " + transaction.getStatus());
				
				if ((transaction.getType() == TransactionType.DEPOSIT || 
					transaction.getType() == TransactionType.REFERRAL_BONUS ||
					transaction.getType() == TransactionType.COMMISSION) && 
					transaction.getAmount().compareTo(BigDecimal.ZERO) > 0) {
					
					approvedBalance = approvedBalance.add(transaction.getAmount());
					totalEarnings = totalEarnings.add(transaction.getAmount());
					System.out.println("💰 Added earnings transaction: ₹" + transaction.getAmount());
					
				} else if (transaction.getType() == TransactionType.WITHDRAW && 
						  transaction.getAmount().compareTo(BigDecimal.ZERO) > 0) {
					
					approvedBalance = approvedBalance.subtract(transaction.getAmount());
					totalWithdrawals = totalWithdrawals.add(transaction.getAmount());
					System.out.println("💸 Subtracted withdrawal: ₹" + transaction.getAmount());
					
				} else if (transaction.getType() == TransactionType.ORDER_PAYMENT) {
					// ORDER_PAYMENT doesn't affect withdrawable balance - it's money spent on products
					System.out.println("🛒 Order payment (ignored for withdrawable balance): ₹" + transaction.getAmount());
				}
			}
			
			// Add approved commissions from ReferralNetwork (ONLY if they're not already in WalletTransaction)
			// Check if any ReferralNetwork commissions are already represented in WalletTransaction
			BigDecimal totalWalletCommissions = approvedTransactions.stream()
				.filter(t -> t.getType() == TransactionType.COMMISSION)
				.map(WalletTransaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			BigDecimal totalReferralNetworkCommissions = approvedCommissions.stream()
				.map(com.example.demo.entity.ReferralNetwork::getCommissionAmount)
				.filter(amount -> amount != null && amount.compareTo(BigDecimal.ZERO) > 0)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			System.out.println("🔍 DEBUG: Total Wallet COMMISSION transactions: ₹" + totalWalletCommissions);
			System.out.println("🔍 DEBUG: Total ReferralNetwork PAID commissions: ₹" + totalReferralNetworkCommissions);
			
			// Only add ReferralNetwork commissions if they're not already in WalletTransaction
			if (totalReferralNetworkCommissions.compareTo(totalWalletCommissions) > 0) {
				BigDecimal additionalCommissions = totalReferralNetworkCommissions.subtract(totalWalletCommissions);
				approvedBalance = approvedBalance.add(additionalCommissions);
				totalEarnings = totalEarnings.add(additionalCommissions);
				System.out.println("💰 Added additional approved commissions from ReferralNetwork: ₹" + additionalCommissions);
			} else {
				System.out.println("ℹ️ All ReferralNetwork commissions are already represented in WalletTransaction - no double counting");
			}
			
			System.out.println("🔍 DEBUG: Wallet transactions found: " + approvedTransactions.size());
			System.out.println("🔍 DEBUG: ReferralNetwork commissions found: " + approvedCommissions.size());
			System.out.println("🔍 DEBUG: Before safety check - approvedBalance: " + approvedBalance);
			
			// Ensure balance is never negative (minimum 0)
			if (approvedBalance.compareTo(BigDecimal.ZERO) < 0) {
				approvedBalance = BigDecimal.ZERO;
			}
			
			Map<String, Object> response = new HashMap<>();
			response.put("approvedBalance", approvedBalance);
			response.put("totalEarnings", totalEarnings);
			response.put("totalWithdrawals", totalWithdrawals);
			response.put("userId", finalAuthenticatedUser.getUserId());
			response.put("userEmail", finalAuthenticatedUser.getEmail());
			
			System.out.println("✅ Approved balance calculated: " + approvedBalance + " (Earnings: " + totalEarnings + ", Withdrawals: " + totalWithdrawals + ")");
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching approved wallet balance: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch approved balance: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get User Profile", description = "Get current user's profile information")
	@GetMapping("/profile")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> getUserProfile(@AuthenticationPrincipal Users user) {
		try {
			Map<String, Object> profile = new HashMap<>();
			profile.put("userId", user.getUserId());
			profile.put("name", user.getName());
			profile.put("email", user.getEmail());
			profile.put("phoneNumber", user.getPhoneNumber());
			profile.put("referenceCode", user.getReferenceCode());
			profile.put("referredByCode", user.getReferredByCode());
			// Use actual referral count instead of database field for consistency
			int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
			profile.put("referralCount", actualReferralCount);
			profile.put("status", user.getStatus());
			profile.put("isFirstOrder", user.getIsFirstOrder());
			profile.put("hasPaidActivation", user.getHasPaidActivation());
			profile.put("role", user.getRole());
			profile.put("tier", user.getTier() != null ? user.getTier().getName() : null);
			profile.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : null);
			profile.put("referredByUser", user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : null);
			profile.put("createdAt", user.getCreatedAt());
			profile.put("updatedAt", user.getUpdatedAt());
			
			return ResponseEntity.ok(profile);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get profile: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get User Referrals", description = "Get all users referred by a specific user")
	@GetMapping("/referrals/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> getUserReferrals(@PathVariable Long userId) {
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOptional.get();
			List<Users> allReferrals = user.getReferredUsers();
			
			// Filter to only count PAID referrals (those who have paid for activation)
			List<Users> paidReferrals = allReferrals.stream()
				.filter(ref -> Boolean.TRUE.equals(ref.getHasPaidActivation()))
				.collect(Collectors.toList());
			
			Map<String, Object> response = new HashMap<>();
			response.put("referrerId", userId);
			response.put("referrerEmail", user.getEmail());
			response.put("referralCount", paidReferrals.size()); // Only count paid referrals
			response.put("referrals", allReferrals.stream().map(ref -> {
				Map<String, Object> refData = new HashMap<>();
				refData.put("userId", ref.getUserId());
				refData.put("email", ref.getEmail());
				refData.put("name", ref.getName());
				refData.put("phoneNumber", ref.getPhoneNumber());
				// Status should be based on payment, not just registration
				refData.put("status", Boolean.TRUE.equals(ref.getHasPaidActivation()) ? "ACTIVE" : "PENDING");
				refData.put("hasPaidActivation", ref.getHasPaidActivation());
				refData.put("createdAt", ref.getCreatedAt());
				return refData;
			}).toList());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get referrals: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get User by ID", description = "Get user details by user ID")
	@GetMapping("/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> getUserById(@PathVariable Long userId) {
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOptional.get();
			Map<String, Object> response = new HashMap<>();
			response.put("userId", user.getUserId());
			response.put("name", user.getName());
			response.put("email", user.getEmail());
			response.put("phoneNumber", user.getPhoneNumber());
			response.put("referenceCode", user.getReferenceCode());
			response.put("referredByCode", user.getReferredByCode());
			// Use actual referral count instead of database field for consistency
			int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
			response.put("referralCount", actualReferralCount);
			response.put("status", user.getStatus());
			response.put("isFirstOrder", user.getIsFirstOrder());
			response.put("hasPaidActivation", user.getHasPaidActivation());
			response.put("role", user.getRole());
			response.put("tier", user.getTier() != null ? user.getTier().getName() : null);
			response.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : null);
			response.put("referredByUser", user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : null);
			response.put("createdAt", user.getCreatedAt());
			response.put("updatedAt", user.getUpdatedAt());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to get user: " + e.getMessage()));
		}
	}

	@Operation(summary = "Check Commission Configuration", description = "Check if MLM commission configuration is properly set up")
	@GetMapping("/commission-config")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> checkCommissionConfig() {
		try {
			// This is a simple endpoint to check if commission config exists
			// We'll inject the repository temporarily
			return ResponseEntity.ok(Collections.singletonMap("message", "Commission config endpoint working"));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to check commission config: " + e.getMessage()));
		}
	}

	@Operation(summary = "Check MLM Commission Config Count", description = "Check how many MLM commission configurations exist")
	@GetMapping("/mlm-config-count")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> checkMLMConfigCount() {
		try {
			// We need to inject MLMCommissionConfigRepository
			// For now, return a simple message
			return ResponseEntity.ok(Collections.singletonMap("message", "MLM config count endpoint working - need to inject repository"));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to check MLM config count: " + e.getMessage()));
		}
	}

	@Operation(summary = "Test MLM Commission Logic", description = "Test MLM commission logic directly")
	@PostMapping("/test-mlm-commission/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> testMLMCommission(@PathVariable Long userId) {
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}
			
			Users user = userOptional.get();
			
			// Create a test order
			Order testOrder = new Order();
			testOrder.setId(999L); // Test order ID
			testOrder.setTotalAmount(new BigDecimal("250.00"));
			testOrder.setUser(user);
			
			// Test MLM commission logic
			System.out.println("🧪 TEST: Starting MLM commission test for user: " + user.getEmail());
			System.out.println("🧪 TEST: User tier: " + (user.getTier() != null ? user.getTier().getName() : "null"));
			System.out.println("🧪 TEST: User level: " + (user.getLevel() != null ? user.getLevel().getLevelNumber() : "null"));
			System.out.println("🧪 TEST: User referredByUser: " + (user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "null"));
			
			Map<String, Object> response = new HashMap<>();
			response.put("message", "MLM commission test completed");
			response.put("userId", userId);
			response.put("userEmail", user.getEmail());
			response.put("tier", user.getTier() != null ? user.getTier().getName() : "null");
			response.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : "null");
			response.put("referredByUser", user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "null");
			response.put("testOrderAmount", testOrder.getTotalAmount());
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to test MLM commission: " + e.getMessage()));
		}
	}

	@Operation(summary = "Test MLM Commission Service Directly", description = "Test MLM commission service directly with a real order")
	@PostMapping("/test-mlm-service/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> testMLMServiceDirectly(@PathVariable Long userId) {
		Map<String, Object> response = new HashMap<>();
		List<String> testMessages = new ArrayList<>();
		
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				testMessages.add("❌ User not found with ID: " + userId);
				response.put("error", "User not found");
				response.put("testMessages", testMessages);
				return ResponseEntity.status(404).body(response);
			}
			
			Users user = userOptional.get();
			testMessages.add("✅ User found: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
			
			// Create a test order
			Order testOrder = new Order();
			testOrder.setId(999L); // Test order ID
			testOrder.setTotalAmount(new BigDecimal("250.00"));
			testOrder.setUser(user);
			testMessages.add("✅ Test order created: ID=" + testOrder.getId() + ", Amount=" + testOrder.getTotalAmount());
			
			// Test MLM commission service directly
			testMessages.add("🎯 About to call MLM commission service directly...");
			testMessages.add("🎯 User: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
			testMessages.add("🎯 User tier: " + (user.getTier() != null ? user.getTier().getName() : "null"));
			testMessages.add("🎯 User level: " + (user.getLevel() != null ? user.getLevel().getLevelNumber() : "null"));
			testMessages.add("🎯 User referredByUser: " + (user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "null"));
			
			// Call MLM commission service directly
			try {
				mlmCommissionService.calculateAndDistributeCommissions(user, testOrder);
				testMessages.add("✅ MLM commission service called successfully!");
				testMessages.add("✅ No exceptions thrown during commission calculation");
			} catch (Exception mlmException) {
				testMessages.add("❌ Exception in MLM commission service: " + mlmException.getMessage());
				testMessages.add("❌ Exception type: " + mlmException.getClass().getSimpleName());
				testMessages.add("❌ Stack trace: " + mlmException.toString());
				response.put("mlmException", mlmException.getMessage());
			}
			
			response.put("message", "MLM commission service test completed");
			response.put("userId", userId);
			response.put("userEmail", user.getEmail());
			response.put("tier", user.getTier() != null ? user.getTier().getName() : "null");
			response.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : "null");
			response.put("referredByUser", user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "null");
			response.put("testOrderAmount", testOrder.getTotalAmount());
			response.put("testMessages", testMessages);
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			testMessages.add("❌ General exception: " + e.getMessage());
			testMessages.add("❌ Stack trace: " + e.toString());
			response.put("error", "Failed to test MLM service: " + e.getMessage());
			response.put("testMessages", testMessages);
			return ResponseEntity.badRequest().body(response);
		}
	}

	@Operation(summary = "Debug MLM Commission Issue", description = "Debug MLM commission issue by returning detailed information")
	@PostMapping("/debug-mlm-commission/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> debugMLMCommission(@PathVariable Long userId) {
		Map<String, Object> debugInfo = new HashMap<>();
		List<String> debugMessages = new ArrayList<>();
		
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				debugMessages.add("❌ User not found with ID: " + userId);
				debugInfo.put("error", "User not found");
				debugInfo.put("debugMessages", debugMessages);
				return ResponseEntity.status(404).body(debugInfo);
			}
			
			Users user = userOptional.get();
			debugMessages.add("✅ User found: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
			
			// Check user details
			debugMessages.add("📊 User Details:");
			debugMessages.add("   - Tier: " + (user.getTier() != null ? user.getTier().getName() : "NULL"));
			debugMessages.add("   - Level: " + (user.getLevel() != null ? user.getLevel().getLevelNumber() : "NULL"));
			debugMessages.add("   - Referred By: " + (user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "NULL"));
			debugMessages.add("   - isFirstOrder: " + user.getIsFirstOrder());
			debugMessages.add("   - hasPaidActivation: " + user.getHasPaidActivation());
			
			// Check referrer details
			if (user.getReferredByUser() != null) {
				Users referrer = user.getReferredByUser();
				debugMessages.add("📊 Referrer Details:");
				debugMessages.add("   - Email: " + referrer.getEmail());
				debugMessages.add("   - ID: " + referrer.getUserId());
				debugMessages.add("   - isFirstOrder: " + referrer.getIsFirstOrder());
				debugMessages.add("   - hasPaidActivation: " + referrer.getHasPaidActivation());
				debugMessages.add("   - Tier: " + (referrer.getTier() != null ? referrer.getTier().getName() : "NULL"));
				debugMessages.add("   - Level: " + (referrer.getLevel() != null ? referrer.getLevel().getLevelNumber() : "NULL"));
				
				// Check MLM condition
				boolean mlmConditionMet = Boolean.FALSE.equals(referrer.getIsFirstOrder());
				debugMessages.add("🔍 MLM Condition Check:");
				debugMessages.add("   - Referrer isFirstOrder = false: " + mlmConditionMet);
				debugMessages.add("   - MLM Commission Should Trigger: " + (mlmConditionMet ? "YES" : "NO"));
			} else {
				debugMessages.add("❌ No referrer found - MLM commissions will not be generated");
			}
			
			// Create test order
			Order testOrder = new Order();
			testOrder.setId(999L);
			testOrder.setTotalAmount(new BigDecimal("250.00"));
			testOrder.setUser(user);
			
			debugMessages.add("📦 Test Order Created:");
			debugMessages.add("   - Order ID: " + testOrder.getId());
			debugMessages.add("   - Amount: " + testOrder.getTotalAmount());
			debugMessages.add("   - User: " + testOrder.getUser().getEmail());
			
			debugInfo.put("message", "MLM commission debug completed");
			debugInfo.put("userId", userId);
			debugInfo.put("userEmail", user.getEmail());
			debugInfo.put("tier", user.getTier() != null ? user.getTier().getName() : "null");
			debugInfo.put("level", user.getLevel() != null ? user.getLevel().getLevelNumber() : "null");
			debugInfo.put("referredByUser", user.getReferredByUser() != null ? user.getReferredByUser().getEmail() : "null");
			debugInfo.put("testOrderAmount", testOrder.getTotalAmount());
			debugInfo.put("debugMessages", debugMessages);
			
			return ResponseEntity.ok(debugInfo);
		} catch (Exception e) {
			debugMessages.add("❌ Exception occurred: " + e.getMessage());
			debugMessages.add("❌ Stack trace: " + e.toString());
			debugInfo.put("error", "Failed to debug MLM commission: " + e.getMessage());
			debugInfo.put("debugMessages", debugMessages);
			return ResponseEntity.badRequest().body(debugInfo);
		}
	}

	@Operation(summary = "Generate referral code for user", description = "Manually generate a referral code for a user who has made payment but doesn't have a referral code")
	@PostMapping("/generate-referral-code/{userId}")
	public ResponseEntity<?> generateReferralCode(@PathVariable Long userId) {
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}

			Users user = userOptional.get();
			
			// Check if user already has a referral code
			if (user.getReferenceCode() != null && !user.getReferenceCode().isEmpty()) {
				return ResponseEntity.ok(Collections.singletonMap("message", 
					"User " + user.getEmail() + " already has referral code: " + user.getReferenceCode()));
			}
			
			// Check if user has made payment (hasPaidActivation = true) AND isFirstOrder = true
			if (!user.getHasPaidActivation()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
					"User " + user.getEmail() + " has not made payment yet. Referral code will be generated after payment."));
			}
			
			if (!user.getIsFirstOrder()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
					"User " + user.getEmail() + " has already placed their first order. Referral code can only be generated for first-time users who have paid."));
			}
			
			// Generate referral code (both conditions met: hasPaidActivation=true AND isFirstOrder=true)
			String referralCode = generateReferenceCode();
			user.setReferenceCode(referralCode);
			userRepository.save(user);
			
			System.out.println("✅ Generated referral code for user " + userId + " (" + user.getEmail() + "): " + referralCode + " (hasPaidActivation=true, isFirstOrder=true)");
			
			return ResponseEntity.ok(Collections.singletonMap("message", 
				"Referral code generated successfully for user " + user.getEmail() + ": " + referralCode + " (hasPaidActivation=true, isFirstOrder=true)"));
				
		} catch (Exception e) {
			System.err.println("❌ Error generating referral code for user " + userId + ": " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
				"Failed to generate referral code: " + e.getMessage()));
		}
	}

	@Operation(summary = "Fix payment status for users with referral codes", description = "Fix payment status for users who have referral codes but missing payment records")
	@PostMapping("/fix-payment-status/{userId}")
	public ResponseEntity<?> fixPaymentStatus(@PathVariable Long userId) {
		try {
			Optional<Users> userOptional = userRepository.findById(userId);
			if (userOptional.isEmpty()) {
				return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
			}

			Users user = userOptional.get();
			
			// Check if user has referral code but no payment activation
			if (user.getReferenceCode() != null && !user.getReferenceCode().isEmpty() && !user.getHasPaidActivation()) {
				// Fix the payment status
				user.setHasPaidActivation(true);
				user.setIsFirstOrder(false);
				userRepository.save(user);
				
				System.out.println("✅ Fixed payment status for user " + userId + " (" + user.getEmail() + ")");
				System.out.println("   - Reference Code: " + user.getReferenceCode());
				System.out.println("   - hasPaidActivation: " + user.getHasPaidActivation());
				System.out.println("   - isFirstOrder: " + user.getIsFirstOrder());
				
				return ResponseEntity.ok(Collections.singletonMap("message", 
					"Payment status fixed successfully for user " + user.getEmail() + 
					" (Reference Code: " + user.getReferenceCode() + ")"));
			} else if (user.getHasPaidActivation()) {
				return ResponseEntity.ok(Collections.singletonMap("message", 
					"User " + user.getEmail() + " already has payment activation"));
			} else {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
					"User " + user.getEmail() + " does not have a referral code"));
			}
		} catch (Exception e) {
			System.err.println("❌ Error fixing payment status for user " + userId + ": " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
				"Failed to fix payment status: " + e.getMessage()));
		}
	}
	
	/**
	 * Generate a unique referral code for users
	 * Format: REF + 6-digit number (e.g., REF123456)
	 * Same logic as OrderService.generateReferenceCode()
	 */
	private String generateReferenceCode() {
		String code;
		do {
			code = "REF" + (100000 + new Random().nextInt(900000));
		} while (userRepository.findByReferenceCode(code).isPresent());
		return code;
	}

	@Operation(summary = "Get Referral Tree", description = "Get complete referral tree structure for admin dashboard")
	@GetMapping("/referral-tree")
	public ResponseEntity<Map<String, Object>> getReferralTree() {
		try {
			System.out.println("🌳 Fetching complete referral tree...");
			
			List<Users> allUsers = userRepository.findAll();
			System.out.println("📊 Found " + allUsers.size() + " users for referral tree");
			
			// Build referral tree structure
			Map<String, Object> treeData = new HashMap<>();
			List<Map<String, Object>> treeNodes = new ArrayList<>();
			
			// Create a map for quick user lookup
			Map<Long, Map<String, Object>> userMap = new HashMap<>();
			
			// First pass: create all user nodes
			for (Users user : allUsers) {
				Map<String, Object> userNode = new HashMap<>();
				userNode.put("id", user.getUserId());
				userNode.put("name", user.getName());
				userNode.put("email", user.getEmail());
				userNode.put("code", user.getReferenceCode() != null ? user.getReferenceCode() : "--");
				userNode.put("tier", user.getTier() != null ? user.getTier().getName() : "Bronze");
				userNode.put("level", user.getLevel() != null ? "L" + user.getLevel().getLevelNumber() : "L1");
				// Use actual referral count instead of database field for consistency
				int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
				userNode.put("referrals", actualReferralCount);
				userNode.put("status", user.getStatus());
				userNode.put("joinDate", user.getCreatedAt());
				userNode.put("referredBy", user.getReferredByCode());
				userNode.put("children", new ArrayList<>());
				
				// Get wallet balance
				Optional<Wallet> wallet = walletRepository.findByUser(user);
				userNode.put("earnings", wallet.isPresent() ? wallet.get().getWalletBalance() : BigDecimal.ZERO);
				
				userMap.put(user.getUserId(), userNode);
				treeNodes.add(userNode);
			}
			
			// Second pass: build parent-child relationships
			List<Map<String, Object>> rootNodes = new ArrayList<>();
			for (Users user : allUsers) {
				Map<String, Object> userNode = userMap.get(user.getUserId());
				
				if (user.getReferredByCode() != null && !user.getReferredByCode().isEmpty()) {
					// Find the referrer user
					Users referrer = allUsers.stream()
						.filter(u -> user.getReferredByCode().equals(u.getReferenceCode()))
						.findFirst()
						.orElse(null);
					
					if (referrer != null) {
						Map<String, Object> referrerNode = userMap.get(referrer.getUserId());
						@SuppressWarnings("unchecked")
						List<Map<String, Object>> children = (List<Map<String, Object>>) referrerNode.get("children");
						children.add(userNode);
					}
				} else {
					// This is a root node (no referrer)
					rootNodes.add(userNode);
				}
			}
			
			treeData.put("tree", rootNodes);
			treeData.put("totalUsers", allUsers.size());
			treeData.put("rootNodes", rootNodes.size());
			
			System.out.println("✅ Referral tree built successfully with " + rootNodes.size() + " root nodes");
			return ResponseEntity.ok(treeData);
			
		} catch (Exception e) {
			System.err.println("❌ Error building referral tree: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Map.of(
				"error", "Failed to build referral tree: " + e.getMessage(),
				"tree", new ArrayList<>(),
				"totalUsers", 0,
				"rootNodes", 0
			));
		}
	}

	// ============================================
	// PHASE 1 OPTIMIZATION: PAGINATED USER ENDPOINT
	// ============================================
	@Operation(summary = "Get All Users (Paginated)", description = "Get paginated list of users with filters - OPTIMIZED")
	@GetMapping("/paginated")
	public ResponseEntity<Map<String, Object>> getAllUsersPaginated(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(required = false) String search,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) String tier,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "DESC") String direction
	) {
		try {
			System.out.println("🔍 Fetching paginated users - Page: " + page + ", Size: " + size);
			
			// Create sort
			Sort sort = direction.equalsIgnoreCase("ASC") 
				? Sort.by(sortBy).ascending() 
				: Sort.by(sortBy).descending();
			
			Pageable pageable = PageRequest.of(page, size, sort);
			
			// Apply filters
			Page<Users> userPage;
			if (search != null && !search.isEmpty()) {
				userPage = userRepository.searchUsers(search, pageable);
			} else if (status != null || tier != null) {
				userPage = userRepository.findByFilters(status, tier, search, pageable);
			} else {
				userPage = userRepository.findAll(pageable);
			}
			
			// Convert to DTOs
			List<Map<String, Object>> userList = new ArrayList<>();
			for (Users user : userPage.getContent()) {
				Map<String, Object> userData = new HashMap<>();
				userData.put("id", user.getUserId());
				userData.put("name", user.getName());
				userData.put("email", user.getEmail());
				userData.put("phoneNumber", user.getPhoneNumber());
				userData.put("referenceCode", user.getReferenceCode());
				userData.put("status", user.getStatus());
				userData.put("role", user.getRole() != null ? user.getRole().toString() : "USER");
				userData.put("hasPaidActivation", user.getHasPaidActivation());
				userData.put("createdAt", user.getCreatedAt());
				userData.put("updatedAt", user.getUpdatedAt());
				userData.put("referralCount", user.getReferralCount());
				
				if (user.getTier() != null) {
					userData.put("tier", user.getTier().getName());
				}
				if (user.getLevel() != null) {
					userData.put("level", "Level " + user.getLevel().getLevelNumber());
				}
				
				userData.put("referredByCode", user.getReferredByCode() != null ? user.getReferredByCode() : "--");
				
				userList.add(userData);
			}
			
			// Build response with pagination metadata
			Map<String, Object> response = new HashMap<>();
			response.put("content", userList);
			response.put("currentPage", userPage.getNumber());
			response.put("totalPages", userPage.getTotalPages());
			response.put("totalElements", userPage.getTotalElements());
			response.put("size", userPage.getSize());
			response.put("hasNext", userPage.hasNext());
			response.put("hasPrevious", userPage.hasPrevious());
			
			System.out.println("✅ Returned page " + page + " with " + userList.size() + " users (Total: " + userPage.getTotalElements() + ")");
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching paginated users: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch users"));
		}
	}
	
	@Operation(summary = "Get All Users", description = "Get list of all users for admin dashboard")
	@GetMapping
	public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
		try {
			System.out.println("🔍 Fetching all users for admin dashboard...");
			
			List<Users> users = userRepository.findAll();
			System.out.println("📊 Found " + users.size() + " users in database");
			
			List<Map<String, Object>> userList = new ArrayList<>();
			
			for (Users user : users) {
				Map<String, Object> userData = new HashMap<>();
				userData.put("id", user.getUserId());
				userData.put("name", user.getName());
				userData.put("email", user.getEmail());
				userData.put("phoneNumber", user.getPhoneNumber());
				userData.put("referenceCode", user.getReferenceCode());
				userData.put("status", user.getStatus());
				userData.put("role", user.getRole() != null ? user.getRole().toString() : "USER");
				userData.put("hasPaidActivation", user.getHasPaidActivation());
				userData.put("createdAt", user.getCreatedAt());
				userData.put("updatedAt", user.getUpdatedAt());
				
				// Get user's tier and level if available
				if (user.getTier() != null) {
					userData.put("tier", user.getTier().getName());
				}
				if (user.getLevel() != null) {
					userData.put("level", "Level " + user.getLevel().getLevelNumber());
				}
				
				// Get wallet balance if available
				Optional<Wallet> wallet = walletRepository.findByUser(user);
				if (wallet.isPresent()) {
					userData.put("walletBalance", wallet.get().getWalletBalance());
				} else {
					userData.put("walletBalance", BigDecimal.ZERO);
				}
				
				// Get referrer information
				userData.put("referredByCode", user.getReferredByCode() != null ? user.getReferredByCode() : "--");
				
				// Use actual referral count instead of database field for consistency
				int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
				userData.put("referralCount", actualReferralCount);
				
				userList.add(userData);
			}
			
			System.out.println("✅ Returning " + userList.size() + " users to admin dashboard");
			return ResponseEntity.ok(userList);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching users: " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonList(
				Map.of("error", "Failed to fetch users: " + e.getMessage())
			));
		}
	}

	@Operation(summary = "Update User Status", description = "Update user status (ACTIVE, SUSPENDED, etc.)")
	@PutMapping("/{userId}/status")
	public ResponseEntity<Map<String, Object>> updateUserStatus(
			@PathVariable Long userId,
			@RequestBody Map<String, String> request,
			jakarta.servlet.http.HttpServletRequest httpRequest,
			@AuthenticationPrincipal Users currentUser) {
		try {
			System.out.println("🔄 Updating user status for ID: " + userId);
			System.out.println("👤 Current user from security context: " + (currentUser != null ? currentUser.getUserId() + " (" + currentUser.getName() + ")" : "NULL"));
			String newStatus = request.get("status");
			
			if (newStatus == null || newStatus.trim().isEmpty()) {
				return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
			}
			
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.notFound().build();
			}
			
			Users user = userOpt.get();
			String oldStatus = user.getStatus();
			user.setStatus(newStatus.toUpperCase());
			userRepository.save(user);
			
			// Log the activity
			String actionType = "SUSPENDED".equals(newStatus.toUpperCase()) ? 
				com.example.demo.entity.ActivityLog.ActionType.USER_SUSPENDED : 
				com.example.demo.entity.ActivityLog.ActionType.USER_ACTIVATED;
			
			activityLogService.logAdminAction(
				currentUser != null ? currentUser.getUserId() : 1L, // Admin ID from security context (fallback to admin ID 1)
				actionType,
				"USER",
				userId,
				String.format("User %s status changed from %s to %s", user.getName(), oldStatus, newStatus),
				oldStatus,
				newStatus,
				httpRequest
			);
			
			System.out.println("✅ User " + userId + " status updated to: " + newStatus);
			return ResponseEntity.ok(Map.of(
				"message", "User status updated successfully",
				"userId", userId,
				"newStatus", newStatus
			));
			
		} catch (Exception e) {
			System.err.println("❌ Error updating user status: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to update user status: " + e.getMessage()));
		}
	}

	@Operation(summary = "Update User Details", description = "Update user information")
	@PutMapping("/{userId}")
	public ResponseEntity<Map<String, Object>> updateUserDetails(
			@PathVariable Long userId,
			@RequestBody Map<String, Object> request,
			jakarta.servlet.http.HttpServletRequest httpRequest,
			@AuthenticationPrincipal Users currentUser) {
		try {
			System.out.println("🔄 Updating user details for ID: " + userId);
			System.out.println("👤 Current user from security context: " + (currentUser != null ? currentUser.getUserId() + " (" + currentUser.getName() + ")" : "NULL"));
			
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.notFound().build();
			}
			
			Users user = userOpt.get();
			Map<String, Object> oldValues = new HashMap<>();
			Map<String, Object> newValues = new HashMap<>();
			
			// Update fields if provided and track changes
			if (request.containsKey("name")) {
				oldValues.put("name", user.getName());
				user.setName((String) request.get("name"));
				newValues.put("name", user.getName());
			}
			if (request.containsKey("email")) {
				oldValues.put("email", user.getEmail());
				user.setEmail((String) request.get("email"));
				newValues.put("email", user.getEmail());
			}
			if (request.containsKey("phoneNumber")) {
				oldValues.put("phoneNumber", user.getPhoneNumber());
				user.setPhoneNumber((String) request.get("phoneNumber"));
				newValues.put("phoneNumber", user.getPhoneNumber());
			}
			if (request.containsKey("status")) {
				oldValues.put("status", user.getStatus());
				user.setStatus((String) request.get("status"));
				newValues.put("status", user.getStatus());
			}
			
			userRepository.save(user);
			
			// Log the activity if there were changes
			if (!oldValues.isEmpty()) {
				activityLogService.logAdminAction(
					currentUser != null ? currentUser.getUserId() : 1L, // Admin ID from security context (fallback to admin ID 1)
					com.example.demo.entity.ActivityLog.ActionType.USER_UPDATED,
					"USER",
					userId,
					String.format("User %s details updated", user.getName()),
					oldValues.toString(),
					newValues.toString(),
					httpRequest
				);
			}
			
			System.out.println("✅ User " + userId + " details updated successfully");
			return ResponseEntity.ok(Map.of(
				"message", "User details updated successfully",
				"userId", userId
			));
			
		} catch (Exception e) {
			System.err.println("❌ Error updating user details: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to update user details: " + e.getMessage()));
		}
	}

	@Operation(summary = "Create Admin User", description = "Create a new admin user with proper credentials")
	@PostMapping("/create-admin")
	public ResponseEntity<Map<String, Object>> createAdminUser(@RequestBody Map<String, String> adminData) {
		try {
			String name = adminData.get("name");
			String email = adminData.get("email");
			String password = adminData.get("password");
			String phoneNumber = adminData.get("phoneNumber");
			
			if (name == null || email == null || password == null) {
				return ResponseEntity.badRequest().body(Map.of("error", "Name, email, and password are required"));
			}
			
			// Check if admin already exists
			if (userRepository.findByEmail(email).isPresent()) {
				return ResponseEntity.badRequest().body(Map.of("error", "Admin with this email already exists"));
			}
			
			// Create admin user
			Users admin = new Users();
			admin.setName(name);
			admin.setEmail(email);
			admin.setPhoneNumber(phoneNumber);
			admin.setPassword(passwordEncoder.encode(password));
			admin.setRole(Role.ADMIN);
			admin.setStatus("ACTIVE");
			admin.setHasPaidActivation(true);
			admin.setIsFirstOrder(false);
			admin.setReferenceCode("ADMIN" + System.currentTimeMillis());
			admin.setReferralCount(0);
			admin.setCreatedAt(new Timestamp(System.currentTimeMillis()));
			admin.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
			
			Users savedAdmin = userRepository.save(admin);
			
			System.out.println("✅ Admin user created successfully: " + email);
			
			return ResponseEntity.ok(Map.of(
				"message", "Admin user created successfully",
				"adminId", savedAdmin.getUserId(),
				"email", savedAdmin.getEmail(),
				"name", savedAdmin.getName(),
				"role", savedAdmin.getRole().toString()
			));
			
		} catch (Exception e) {
			System.err.println("❌ Error creating admin user: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to create admin user: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get Tier Level Breakdown", description = "Get tier and level breakdown with user statistics for overview dashboard using configurable referral rewards structure")
	@GetMapping("/tier-level-breakdown")
	public ResponseEntity<Map<String, Object>> getTierLevelBreakdown() {
		try {
			System.out.println("🔍 Fetching tier level breakdown with configurable referral rewards structure...");
			
			// Get tier structure from database
			Map<String, Object> tierStructure = getTierStructureFromDatabase();
			
			// Get all users to calculate statistics
			List<Users> allUsers = userRepository.findAll();
			System.out.println("📊 Found " + allUsers.size() + " users");
			
			Map<String, Object> result = new HashMap<>();
			
			// Process each tier
			for (Map.Entry<String, Object> entry : tierStructure.entrySet()) {
				String tierName = entry.getKey();
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> levels = (List<Map<String, Object>>) entry.getValue();
				
				Map<String, Object> tierData = new HashMap<>();
				List<Map<String, Object>> pieData = new ArrayList<>();
				List<Map<String, Object>> levelData = new ArrayList<>();
				
				for (Map<String, Object> levelInfo : levels) {
					int levelNumber = (Integer) levelInfo.get("level");
					int requiredReferrals = (Integer) levelInfo.get("referrals");
					String reward = (String) levelInfo.get("reward");
					
					// Count users who have reached this level (have >= required referrals)
					long userCount = allUsers.stream()
						.filter(user -> (user.getReferredUsers() != null ? user.getReferredUsers().size() : 0) >= requiredReferrals)
						.count();
					
					// Add to pie chart data
					pieData.add(Map.of(
						"label", "Level " + levelNumber,
						"value", userCount
					));
					
					// Add to level data
					Map<String, Object> levelDataItem = new HashMap<>();
					levelDataItem.put("level", levelNumber);
					levelDataItem.put("referrals", requiredReferrals);
					levelDataItem.put("reward", reward);
					levelDataItem.put("image", "/api/placeholder/80/80"); // Placeholder image
					levelDataItem.put("userCount", userCount);
					levelData.add(levelDataItem);
				}
				
				tierData.put("pie", pieData);
				tierData.put("levels", levelData);
				result.put(tierName, tierData);
			}
			
			System.out.println("✅ Configurable tier level breakdown calculated successfully");
			return ResponseEntity.ok(result);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching tier level breakdown: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch tier level breakdown: " + e.getMessage()));
		}
	}

	@Operation(summary = "Sync Referral Counts", description = "Sync referral_count database field with actual referral records")
	@PostMapping("/sync-referral-counts")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Map<String, Object>> syncReferralCounts() {
		try {
			System.out.println("🔄 Starting referral count synchronization...");
			
			List<Users> allUsers = userRepository.findAll();
			int totalUsers = allUsers.size();
			int usersUpdated = 0;
			int discrepanciesFound = 0;
			
			for (Users user : allUsers) {
				// Get actual referral count
				int actualReferralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
				int databaseReferralCount = user.getReferralCount();
				
				// Check for discrepancy
				if (actualReferralCount != databaseReferralCount) {
					discrepanciesFound++;
					System.out.println("⚠️ Discrepancy found for user " + user.getEmail() + 
						": DB=" + databaseReferralCount + ", Actual=" + actualReferralCount);
					
					// Update database field to match actual count
					user.setReferralCount(actualReferralCount);
					userRepository.save(user);
					usersUpdated++;
					
					System.out.println("✅ Updated user " + user.getEmail() + 
						" referral_count from " + databaseReferralCount + " to " + actualReferralCount);
				}
			}
			
			Map<String, Object> result = new HashMap<>();
			result.put("message", "Referral count synchronization completed");
			result.put("totalUsers", totalUsers);
			result.put("discrepanciesFound", discrepanciesFound);
			result.put("usersUpdated", usersUpdated);
			result.put("timestamp", java.time.LocalDateTime.now());
			
			System.out.println("✅ Synchronization complete: " + discrepanciesFound + " discrepancies found, " + usersUpdated + " users updated");
			
			return ResponseEntity.ok(result);
			
		} catch (Exception e) {
			System.err.println("❌ Error during referral count synchronization: " + e.getMessage());
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", 
				"Failed to sync referral counts: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get analytics data", description = "Get comprehensive analytics data for admin dashboard")
	@GetMapping("/analytics")
	public ResponseEntity<Map<String, Object>> getAnalytics() {
		try {
			System.out.println("📊 Fetching analytics data...");
			
			// Get basic user statistics
			List<Users> allUsers = userRepository.findAll();
			long totalUsers = allUsers.size();
			long activeUsers = allUsers.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count();
			long paidUsers = allUsers.stream().filter(Users::getHasPaidActivation).count();
			
			// Get tier breakdown
			Map<String, Long> tierBreakdown = new HashMap<>();
			for (Users user : allUsers) {
				if (user.getTier() != null) {
					String tierName = user.getTier().getName();
					tierBreakdown.put(tierName, tierBreakdown.getOrDefault(tierName, 0L) + 1);
				}
			}
			
			// Get total earnings
			BigDecimal totalEarnings = allUsers.stream()
				.filter(u -> u.getWallet() != null)
				.map(u -> u.getWallet().getWalletBalance())
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			// Get total referrals
			int totalReferrals = allUsers.stream()
				.mapToInt(Users::getReferralCount)
				.sum();
			
			Map<String, Object> analytics = new HashMap<>();
			analytics.put("totalUsers", totalUsers);
			analytics.put("activeUsers", activeUsers);
			analytics.put("paidUsers", paidUsers);
			analytics.put("totalEarnings", totalEarnings);
			analytics.put("totalReferrals", totalReferrals);
			analytics.put("tierBreakdown", tierBreakdown);
			analytics.put("conversionRate", totalUsers > 0 ? (double) paidUsers / totalUsers * 100 : 0);
			
			System.out.println("✅ Analytics data fetched successfully");
			return ResponseEntity.ok(analytics);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching analytics: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch analytics: " + e.getMessage()));
		}
	}

	@Operation(summary = "Get top performers", description = "Get top performing users based on referrals and earnings")
	@GetMapping("/top-performers")
	public ResponseEntity<?> getTopPerformers() {
		try {
			// Get all users with their referral counts and earnings
			List<Users> allUsers = userRepository.findAll();
			List<Map<String, Object>> performers = new ArrayList<>();
			
			for (Users user : allUsers) {
				// Get user's total earnings from commissions
				BigDecimal totalEarnings = user.getWallet() != null ? 
					user.getWallet().getWalletBalance() : BigDecimal.ZERO;
				
				// Use actual referral count instead of database field for consistency
				int referralCount = user.getReferredUsers() != null ? user.getReferredUsers().size() : 0;
				
				// Only include users with referrals
				if (referralCount > 0) {
					Map<String, Object> performer = new HashMap<>();
					performer.put("name", user.getName());
					performer.put("level", user.getTier() != null ? user.getTier().getName() : "Bronze");
					performer.put("referrals", referralCount);
					performer.put("amount", totalEarnings);
					performer.put("currency", "INR");
					performers.add(performer);
				}
			}
			
			// Sort by earnings (descending) and take top 10
			performers.sort((a, b) -> {
				BigDecimal amountA = (BigDecimal) a.get("amount");
				BigDecimal amountB = (BigDecimal) b.get("amount");
				return amountB.compareTo(amountA);
			});
			
			// Return top 10 performers
			List<Map<String, Object>> topPerformers = performers.stream()
				.limit(10)
				.collect(java.util.stream.Collectors.toList());
			
			return ResponseEntity.ok(topPerformers);
			
		} catch (Exception e) {
			System.err.println("❌ Error fetching top performers: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch top performers: " + e.getMessage()));
		}
	}

	private Map<String, Object> getTierStructureFromDatabase() {
		Map<String, Object> structure = new HashMap<>();
		
		// Get all tiers
		List<com.example.demo.entity.Tier> tiers = tierRepository.findAll();
		
		for (com.example.demo.entity.Tier tier : tiers) {
			String tierName = tier.getName().toLowerCase();
			
			// Get all levels for this tier
			List<com.example.demo.entity.Level> levels = levelRepository.findByTierOrderByLevelNumberAsc(tier);
			
			List<Map<String, Object>> levelList = levels.stream()
				.map(level -> {
					Map<String, Object> levelMap = new HashMap<>();
					levelMap.put("level", level.getLevelNumber());
					levelMap.put("referrals", level.getRequiredReferrals());
					levelMap.put("reward", level.getReward() != null ? level.getReward().getRewardName() : "No Reward");
					return levelMap;
				})
				.collect(java.util.stream.Collectors.toList());
			
			structure.put(tierName, levelList);
		}
		
		return structure;
	}

	@Operation(summary = "Clean up legacy referral bonus data for specific user", description = "Remove legacy referral bonus transactions and reset wallet balance (Admin only)")
	@PostMapping("/cleanup-legacy-data/{userId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> cleanupLegacyData(@PathVariable Long userId) {
		try {
			System.out.println("🧹 Starting legacy data cleanup for user: " + userId);
			
			// Find the user
			Optional<Users> userOpt = userRepository.findById(userId);
			if (userOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User not found with ID: " + userId));
			}
			
			Users user = userOpt.get();
			
			// Find the user's wallet
			Optional<Wallet> walletOpt = walletRepository.findByUser(user);
			if (walletOpt.isEmpty()) {
				return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Wallet not found for user: " + user.getEmail()));
			}
			
			Wallet wallet = walletOpt.get();
			Long walletId = wallet.getId();
			
			// Count legacy REFERRAL_BONUS transactions before deletion
			List<WalletTransaction> legacyTransactions = walletTransactionRepository.findAll()
				.stream()
				.filter(t -> t.getWallet() != null && t.getWallet().getId().equals(walletId) && 
					t.getType() == TransactionType.REFERRAL_BONUS)
				.collect(Collectors.toList());
			
			int deletedTransactionCount = legacyTransactions.size();
			BigDecimal totalLegacyAmount = legacyTransactions.stream()
				.map(WalletTransaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			// Delete legacy REFERRAL_BONUS transactions
			for (WalletTransaction transaction : legacyTransactions) {
				walletTransactionRepository.delete(transaction);
				System.out.println("🗑️ Deleted legacy transaction: " + transaction.getId() + " (Amount: " + transaction.getAmount() + ")");
			}
			
			// Delete legacy referral records (if any)
			List<Referral> legacyReferrals = referralRepository.findAll()
				.stream()
				.filter(r -> r.getReferrerPhoneNumber() != null && r.getReferrerPhoneNumber().equals(user.getPhoneNumber()))
				.collect(Collectors.toList());
			
			int deletedReferralCount = legacyReferrals.size();
			for (Referral referral : legacyReferrals) {
				referralRepository.delete(referral);
				System.out.println("🗑️ Deleted legacy referral record: " + referral.getId());
			}
			
			// Reset wallet balance to 0 (since we're removing all legacy bonuses)
			BigDecimal previousBalance = wallet.getWalletBalance();
			wallet.setWalletBalance(BigDecimal.ZERO);
			walletRepository.save(wallet);
			
			System.out.println("✅ Legacy data cleanup completed for user: " + user.getEmail());
			System.out.println("   - Deleted transactions: " + deletedTransactionCount);
			System.out.println("   - Deleted referrals: " + deletedReferralCount);
			System.out.println("   - Legacy amount removed: " + totalLegacyAmount);
			System.out.println("   - Previous balance: " + previousBalance);
			System.out.println("   - New balance: " + wallet.getWalletBalance());
			
			Map<String, Object> response = new HashMap<>();
			response.put("message", "Legacy data cleanup completed successfully");
			response.put("userId", userId);
			response.put("userEmail", user.getEmail());
			response.put("deletedTransactions", deletedTransactionCount);
			response.put("deletedReferrals", deletedReferralCount);
			response.put("legacyAmountRemoved", totalLegacyAmount);
			response.put("previousBalance", previousBalance);
			response.put("newBalance", wallet.getWalletBalance());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			System.err.println("❌ Error cleaning up legacy data for user " + userId + ": " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Failed to cleanup legacy data: " + e.getMessage()));
		}
	}

}
