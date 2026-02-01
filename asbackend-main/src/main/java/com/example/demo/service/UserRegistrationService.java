package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.entity.*;
import com.example.demo.entity.enums.Role;
import com.example.demo.entity.enums.RewardType;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.repository.*;
import jakarta.transaction.Transactional;

@Service
public class UserRegistrationService {


	@Autowired
	private UserRepository userRepository;

	@Autowired
	private WalletRepository walletRepository;




	@Autowired
	private TierRepository tierRepo;

	@Autowired
	private LevelRepository levelRepo;

	@Autowired
	private RewardRepository rewardRepo;

	@Autowired
	private UserRewardRepository userRewardRepo;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	UserProgressService progressService;
	
	@Autowired
	SendGridEmailService sendGridEmailService;

	@Autowired
	private OtpVerificationRepository otpVerificationRepository;

	@Autowired
	private PendingUserRepository pendingUserRepository;

	@Autowired
	private TierRepository tierRepository;

	@Autowired
	private LevelRepository levelRepository;


	// Send OTP to email using SMTP
	public void sendOtp(String email) {
		try {
			String otp = String.format("%06d", new Random().nextInt(999999));
					
			Optional<OtpVerification> emailIsExist = otpVerificationRepository.findByEmailAndIsUsedFalse(email);
			// Store OTP in database with 10 minutes expiry
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
			OtpVerification otpVerification;
			
			if(emailIsExist.isPresent()) {
				otpVerification = emailIsExist.get();
				otpVerification.setOtp(otp);
				otpVerification.setExpiresAt(expiresAt);
				otpVerification.setIsUsed(false);
			} else {
				otpVerification = new OtpVerification(email, otp, expiresAt);
			}
			 OtpVerification savedOtp = otpVerificationRepository.save(otpVerification);

			System.out.println("📧 OTP Generation Debug:");
			System.out.println("📧 Email: " + email);
			System.out.println("🔢 Generated OTP: " + otp);
			System.out.println("💾 Stored in database with expiry: " + expiresAt);
			System.out.println("💾 OTP saved with ID: " + savedOtp.getId());
			System.out.println("✅ OTP successfully stored in database");

			// Try SendGrid first, then fallback to SMTP
			try {
				sendGridEmailService.sendOtpEmail(email, otp);
				System.out.println("✅ SendGrid email sent successfully to: " + email);
			} catch (Exception e) {
				System.err.println("❌ SendGrid failed for: " + email + ". Error: " + e.getMessage());
				System.err.println("🔄 Falling back to SMTP...");

				// Fallback to SMTP
				try {
					SimpleMailMessage message = new SimpleMailMessage();
					message.setTo(email);
					message.setSubject("Your OTP for Verification");
					message.setText("Dear user,\n\nYour OTP is: " + otp + "\n\nPlease verify within 10 minutes.");

					mailSender.send(message);
					System.out.println("✅ SMTP fallback email sent successfully to: " + email);
				} catch (Exception smtpError) {
					System.err.println(
							"❌ SMTP fallback also failed for: " + email + ". Error: " + smtpError.getMessage());
					System.err.println("⚠️ Email delivery failed, but OTP is stored for testing");
				}
			}
		} catch (Exception e) {
			System.err.println("Error in sendOtp method: " + e.getMessage());
			// Don't throw exception, just log the error
		}
	}

	// Register request → store in database + send OTP
	public String registerOrSendOtp(Users user) {
		try {
			System.out.println("🔧 Starting registerOrSendOtp for: " + user.getEmail());
			
		// Validate input
		if (user == null || user.getEmail() == null || user.getEmail().trim().isEmpty()) {
			throw new IllegalArgumentException("User or email cannot be null or empty.");
		}
		
		// Validate email format
		String email = user.getEmail().trim().toLowerCase();
		String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
		if (!email.matches(emailRegex)) {
			System.out.println("❌ Invalid email format: " + email);
			throw new IllegalArgumentException("Invalid email format. Please enter a valid email address.");
		}
		System.out.println("✅ Valid email format: " + email);
		
		if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
			throw new IllegalArgumentException("Phone number cannot be null or empty.");
		}
		
		// Validate phone number format (must be exactly 10 digits)
		String phoneNumber = user.getPhoneNumber().trim();
		if (!phoneNumber.matches("^[0-9]{10}$")) {
			System.out.println("❌ Invalid phone number format: " + phoneNumber);
			throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
		}
		System.out.println("✅ Valid phone number format: " + phoneNumber);
		
		// Validate password (moved here before other checks)
		if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
			throw new IllegalArgumentException("Password cannot be null or empty.");
		}
		
		// Validate password length (6-20 characters)
		String password = user.getPassword();
		if (password.length() < 6) {
			System.out.println("❌ Password too short: " + password.length() + " characters");
			throw new IllegalArgumentException("Password must be at least 6 characters long.");
		}
		if (password.length() > 20) {
			System.out.println("❌ Password too long: " + password.length() + " characters");
			throw new IllegalArgumentException("Password must not exceed 20 characters.");
		}
		System.out.println("✅ Valid password length: " + password.length() + " characters");
		
		// Check if email already exists in registered users
			Optional<Users> existingUser = userRepository.findByEmail(user.getEmail());
			if (existingUser.isPresent()) {
				System.out.println("❌ Email already registered: " + user.getEmail());
				throw new RuntimeException("Email already registered. Please login or use forgot password.");
			}
			
			// Check if phone number already exists in registered users
			Optional<Users> existingPhone = userRepository.findByPhoneNumber(user.getPhoneNumber());
			if (existingPhone.isPresent()) {
				System.out.println("❌ Phone number already registered: " + user.getPhoneNumber());
				throw new RuntimeException("Phone number already registered. Please use a different phone number.");
			}
			
			// Check if email exists in pending users
			Optional<PendingUser> existingPendingEmail = pendingUserRepository.findByEmail(user.getEmail());
			if (existingPendingEmail.isPresent()) {
				PendingUser pending = existingPendingEmail.get();
				
				// If pending user is expired, delete it and create a new one
				if (pending.isExpired()) {
					System.out.println("🕐 Deleting expired pending user for email: " + user.getEmail());
					pendingUserRepository.deleteByEmail(user.getEmail());
				} else {
					// If not expired, throw error
					System.out.println("❌ Email already registered but not verified: " + user.getEmail());
					throw new RuntimeException("Email already registered. Please check your email for OTP or wait for the verification to expire.");
				}
			}
			
			// Check if phone number exists in pending users
			Optional<PendingUser> existingPendingPhone = pendingUserRepository.findByPhoneNumber(user.getPhoneNumber());
			if (existingPendingPhone.isPresent()) {
				PendingUser pending = existingPendingPhone.get();
				
				// If pending user is expired, delete it
				if (pending.isExpired()) {
					System.out.println("🕐 Deleting expired pending user for phone: " + user.getPhoneNumber());
					pendingUserRepository.delete(pending);
				} else {
					// If not expired, throw error
					System.out.println("❌ Phone number already registered but not verified: " + user.getPhoneNumber());
					throw new RuntimeException("Phone number already registered. Please use a different phone number or wait for the verification to expire.");
				}
			}
			
		System.out.println("🆕 New user registration for: " + user.getEmail());
		
		// Validate referral code if provided (optional but must be valid if present)
		if (user.getReferredByCode() != null && !user.getReferredByCode().trim().isEmpty()) {
			String referralCode = user.getReferredByCode().trim();
			Optional<Users> referrer = userRepository.findByReferenceCode(referralCode);
			if (referrer.isEmpty()) {
				System.out.println("❌ Invalid referral code provided: " + referralCode);
				throw new RuntimeException("Invalid referral code. Please check the code and try again.");
			}
			System.out.println("✅ Valid referral code: " + referralCode + " (Referrer: " + referrer.get().getName() + ")");
		}

		// Store pending user in database
		System.out.println("💾 Creating new pending user for: " + user.getEmail());
			PendingUser pendingUser = new PendingUser(
				user.getEmail(),
				user.getName(),
				user.getPhoneNumber(),
				passwordEncoder.encode(user.getPassword()),
				user.getReferredByCode()
			);
			pendingUserRepository.save(pendingUser);
			System.out.println("✅ Pending user saved successfully");

			sendOtp(user.getEmail());
			return "OTP sent for new user registration. Please verify.";
		} catch (IllegalArgumentException e) {
			System.err.println("❌ Validation error in registerOrSendOtp: " + e.getMessage());
			throw e;
		} catch (RuntimeException e) {
			System.err.println("❌ Runtime error in registerOrSendOtp: " + e.getMessage());
			throw e;
		} catch (Exception e) {
			System.err.println("❌ Error in registerOrSendOtp for: " + (user != null ? user.getEmail() : "null"));
			System.err.println("❌ Error details: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Registration failed: " + e.getMessage(), e);
		}
	}

	// Verify OTP & register user
	@Transactional
	public Users verifyOtpAndRegister(String email, String otp) {
		System.out.println("🔧 Starting OTP verification and user registration for: " + email);
		Optional<OtpVerification> otpVerificationOpt = otpVerificationRepository.findByEmailAndOtpAndIsUsedFalse(email, otp);
		
		System.out.println("🔍 OTP Verification Debug:");
		System.out.println("📧 Email: " + email);
		System.out.println("🔢 Provided OTP: " + otp);
		System.out.println("💾 Found OTP in database: " + otpVerificationOpt.isPresent());

		if (otpVerificationOpt.isPresent()) {
			OtpVerification otpVerification = otpVerificationOpt.get();
			
			// Check if OTP is expired
			if (otpVerification.isExpired()) {
				System.out.println("❌ OTP has expired");
				throw new RuntimeException("OTP has expired. Please request a new one.");
			}
			
			// Mark OTP as used
			otpVerification.setIsUsed(true);
			otpVerificationRepository.save(otpVerification);

			// Get pending user from database
			Optional<PendingUser> pendingUserOpt = pendingUserRepository.findByEmail(email);
			if (pendingUserOpt.isEmpty()) {
				throw new RuntimeException("No pending user found for this email.");
			}
			
			PendingUser pendingUser = pendingUserOpt.get();
			
			// Create Users entity from PendingUser
			Users user = new Users();
			user.setEmail(pendingUser.getEmail());
			user.setName(pendingUser.getName());
			user.setPhoneNumber(pendingUser.getPhoneNumber());
			user.setPassword(pendingUser.getPassword());
			user.setReferredByCode(pendingUser.getReferredByCode());

			user.setStatus("ACTIVE");
			user.setReferenceCode(null); // Only after first purchase
			user.setIsFirstOrder(true);
			user.setRole(Role.USER); // Set default role
			user.setHasPaidActivation(false); // Set default activation status

		// Default Tier & Level - Create if not exists
		Tier defaultTier = tierRepo.findByName("BRONZE")
				.orElseGet(() -> {
					System.out.println("Creating default BRONZE tier...");
					return tierRepo.save(Tier.builder().name("BRONZE").description("entry tier").build());
				});

		Level defaultLevel = levelRepo.findByTierAndLevelNumber(defaultTier, 1)
				.orElseGet(() -> {
					System.out.println("Creating default Level 1 for BRONZE tier...");
					// Create a basic reward for level 1
					Reward defaultReward = rewardRepo.save(
						Reward.builder()
							.rewardName("Welcome Gift")
							.rewardType(RewardType.GIFT)
							.rewardValue(1000.0)
							.build()
					);
					
					Level newLevel = levelRepo.save(
						Level.builder()
							.tier(defaultTier)
							.levelNumber(1)
							.reward(defaultReward)
							.requiredReferrals(1)
							.build()
					);
					
					// Note: UserReward will be created after user is saved
					
					return newLevel;
				});

			user.setTier(defaultTier);
			user.setLevel(defaultLevel);
			user.setReferralCount(0);

			// Optional referredBy logic
			if (user.getReferredByCode() != null && !user.getReferredByCode().isEmpty()) {
				Users referrer = userRepository.findByReferenceCode(user.getReferredByCode())
						.orElseThrow(() -> new RuntimeException("Invalid referral code. Referrer does not exist."));
				user.setReferredByUser(referrer);
			} else {
				user.setReferredByUser(null);
			}

			// Save user
			user = userRepository.save(user);
			
			// Delete pending user from database
			pendingUserRepository.deleteByEmail(email);

			// Create UserReward entry for the default level
			UserReward userReward = UserReward.builder()
				.user(user)
				.reward(defaultLevel.getReward())
				.level(defaultLevel)
				.isClaimed(false)
				.build();
			userRewardRepo.save(userReward);

			// Create Wallet - Enhanced with better error handling
			try {
				Optional<Wallet> existingWallet = walletRepository.findByUser(user);
				Wallet wallet;
				if (existingWallet.isEmpty()) {
					System.out.println("🔧 Creating wallet for user: " + user.getEmail());
					wallet = new Wallet();
					wallet.setUser(user);
					wallet.setWalletBalance(BigDecimal.ZERO);
					wallet.setIsAdmin(false);
					wallet.setUserPhoneNumber(user.getPhoneNumber());
					
					// Save wallet first
					wallet = walletRepository.save(wallet);
					System.out.println("✅ Wallet created successfully with ID: " + wallet.getId());
					
					// Set wallet reference in user
					user.setWallet(wallet);
					System.out.println("✅ Wallet setup completed - no initial transaction needed");
				} else {
					wallet = existingWallet.get();
					user.setWallet(wallet);
					System.out.println("✅ Using existing wallet for user: " + user.getEmail());
				}
			} catch (Exception e) {
				System.err.println("❌ Error creating wallet for user: " + user.getEmail());
				System.err.println("Error details: " + e.getMessage());
				e.printStackTrace();
				throw new RuntimeException("Failed to create wallet for user: " + e.getMessage(), e);
			}

			return user;
		}

		throw new RuntimeException("Invalid OTP.");
	}

	// Method for testing - get current OTP for an email
	public String getOtpForTesting(String email) {
		System.out.println("🔍 getOtpForTesting called for email: " + email);
		try {
			// First, let's check all OTPs for this email
			List<OtpVerification> allOtps = otpVerificationRepository.findAll().stream()
				.filter(otp -> otp.getEmail().equals(email))
				.collect(java.util.stream.Collectors.toList());
			
			System.out.println("🔍 Total OTPs found for email: " + allOtps.size());
			for (OtpVerification otp : allOtps) {
				System.out.println("🔍 OTP ID: " + otp.getId() + ", OTP: " + otp.getOtp() + 
					", Used: " + otp.getIsUsed() + ", Expired: " + otp.isExpired());
			}
			
			Optional<OtpVerification> otpVerification = otpVerificationRepository.findByEmailAndIsUsedFalse(email);
			System.out.println("🔍 OTP verification found: " + otpVerification.isPresent());
			if (otpVerification.isPresent()) {
				System.out.println("🔍 OTP: " + otpVerification.get().getOtp());
			}
			return otpVerification.map(OtpVerification::getOtp).orElse(null);
		} catch (Exception e) {
			System.err.println("❌ Error in getOtpForTesting: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	// Method for testing - create user directly without OTP verification
	public Users createUserDirectly(RegisterRequest user) {
		System.out.println("🔍 Creating user directly: " + user.getEmail());
		try {
			// Check if user already exists
			Optional<Users> existing = userRepository.findByEmail(user.getEmail());
			if (existing.isPresent()) {
				throw new RuntimeException("User already exists with this email");
			}

			// Create new user
			Users newUser = new Users();
			newUser.setName(user.getName());
			newUser.setEmail(user.getEmail());
			newUser.setPassword(user.getPassword());
			newUser.setPhoneNumber(user.getPhoneNumber());
			newUser.setReferredByCode(user.getReferredByCode());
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
			if (user.getReferredByCode() != null && !user.getReferredByCode().isEmpty()) {
				Users referrer = userRepository.findByReferenceCode(user.getReferredByCode())
					.orElseThrow(() -> new RuntimeException("Invalid referral code. Referrer does not exist."));
				newUser.setReferredByUser(referrer);
			} else {
				newUser.setReferredByUser(null);
			}

			// Save user
			newUser = userRepository.save(newUser);

			// Create wallet
			Wallet wallet = new Wallet();
			wallet.setUser(newUser);
			wallet.setWalletBalance(BigDecimal.ZERO);
			walletRepository.save(wallet);

			// Create UserReward entry
			UserReward userReward = UserReward.builder()
				.user(newUser)
				.reward(defaultLevel.getReward())
				.level(defaultLevel)
				.isClaimed(false)
				.build();
			userRewardRepo.save(userReward);

			System.out.println("✅ User created directly: " + newUser.getEmail() + " with ID: " + newUser.getUserId());
			return newUser;
		} catch (Exception e) {
			System.err.println("❌ Error creating user directly: " + e.getMessage());
			e.printStackTrace();
			throw e;
		}
	}

	// Method for testing - get all pending users
	public Map<String, Object> getPendingUsersForTesting() {
		Map<String, Object> result = new HashMap<>();
		
		// Count pending users in database
		long pendingUsersCount = pendingUserRepository.count();
		result.put("pendingUsersCount", pendingUsersCount);
		
		// Get pending user emails
		List<String> pendingUserEmails = pendingUserRepository.findAll().stream()
			.map(PendingUser::getEmail)
			.collect(java.util.stream.Collectors.toList());
		result.put("pendingUsersEmails", pendingUserEmails);
		
		// Count active OTPs in database
		long activeOtpCount = otpVerificationRepository.findAll().stream()
			.filter(otp -> !otp.getIsUsed() && !otp.isExpired())
			.count();
		result.put("activeOtpCount", activeOtpCount);
		
		return result;
	}

	// Method for testing - test database tables
	public Map<String, Object> testDatabaseTables() {
		Map<String, Object> result = new HashMap<>();
		
		try {
			// Test OtpVerification table
			long otpCount = otpVerificationRepository.count();
			result.put("otpVerificationTableExists", true);
			result.put("otpVerificationCount", otpCount);
		} catch (Exception e) {
			result.put("otpVerificationTableExists", false);
			result.put("otpVerificationError", e.getMessage());
		}
		
		try {
			// Test PendingUser table
			long pendingUserCount = pendingUserRepository.count();
			result.put("pendingUserTableExists", true);
			result.put("pendingUserCount", pendingUserCount);
		} catch (Exception e) {
			result.put("pendingUserTableExists", false);
			result.put("pendingUserError", e.getMessage());
		}
		
		return result;
	}

	// Method for testing - get all OTPs for an email
	public Map<String, Object> getAllOtpsForEmail(String email) {
		Map<String, Object> result = new HashMap<>();
		
		try {
			List<OtpVerification> allOtps = otpVerificationRepository.findAll().stream()
				.filter(otp -> otp.getEmail().equals(email))
				.collect(java.util.stream.Collectors.toList());
			
			result.put("email", email);
			result.put("totalOtps", allOtps.size());
			
			List<Map<String, Object>> otpDetails = allOtps.stream()
				.map(otp -> {
					Map<String, Object> details = new HashMap<>();
					details.put("otp", otp.getOtp());
					details.put("isUsed", otp.getIsUsed());
					details.put("isExpired", otp.isExpired());
					details.put("createdAt", otp.getCreatedAt());
					details.put("expiresAt", otp.getExpiresAt());
					return details;
				})
				.collect(java.util.stream.Collectors.toList());
			
			result.put("otpDetails", otpDetails);
			
		} catch (Exception e) {
			result.put("error", e.getMessage());
		}
		
		return result;
	}

	// Method for testing - test OTP repository method
	public Map<String, Object> testOtpRepository(String email, String otp) {
		Map<String, Object> result = new HashMap<>();
		
		try {
			// Test the exact method used in verification
			Optional<OtpVerification> otpVerificationOpt = otpVerificationRepository.findByEmailAndOtpAndIsUsedFalse(email, otp);
			
			result.put("email", email);
			result.put("otp", otp);
			result.put("found", otpVerificationOpt.isPresent());
			
			if (otpVerificationOpt.isPresent()) {
				OtpVerification otpVerification = otpVerificationOpt.get();
				result.put("isExpired", otpVerification.isExpired());
				result.put("isUsed", otpVerification.getIsUsed());
				result.put("createdAt", otpVerification.getCreatedAt());
				result.put("expiresAt", otpVerification.getExpiresAt());
			}
			
		} catch (Exception e) {
			result.put("error", e.getMessage());
		}
		
		return result;
	}
	
	// Scheduled cleanup for expired pending users and OTPs
	@Scheduled(fixedRate = 3600000) // Run every hour (3600000 ms = 1 hour)
	public void cleanupExpiredPendingUsers() {
		try {
			LocalDateTime currentTime = LocalDateTime.now();
			
			// Cleanup expired pending users
			long expiredPendingCount = pendingUserRepository.countExpiredPendingUsers(currentTime);
			if (expiredPendingCount > 0) {
				System.out.println("🧹 Cleaning up " + expiredPendingCount + " expired pending users...");
				pendingUserRepository.deleteExpiredPendingUsers(currentTime);
				System.out.println("✅ Cleaned up " + expiredPendingCount + " expired pending users");
			}
			
			// Cleanup expired OTPs
			System.out.println("🧹 Cleaning up expired OTPs...");
			otpVerificationRepository.deleteExpiredOtps(currentTime);
			System.out.println("✅ Cleaned up expired OTPs");
			
		} catch (Exception e) {
			System.err.println("❌ Error during cleanup: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
