# CQ Wealth Backend API - Terms & Developer Guide

## 📋 Table of Contents
1. [Backend System Overview](#backend-system-overview)
2. [API Terms of Use](#api-terms-of-use)
3. [Developer Guide](#developer-guide)
4. [Security Guidelines](#security-guidelines)
5. [Best Practices](#best-practices)

---

## 🎯 Backend System Overview

### **What is the Backend System?**

The CQ Wealth Backend (asbackend) is a **Spring Boot REST API** that powers:
- User authentication and authorization
- MLM commission calculations
- Payment processing (Razorpay integration)
- Referral tracking and rewards
- Withdrawal management
- Order processing
- Database operations

### **Technology Stack:**
- **Framework:** Spring Boot 3.x
- **Database:** PostgreSQL (Railway)
- **Security:** Spring Security + JWT
- **Payment:** Razorpay API
- **Build Tool:** Maven
- **Deployment:** Railway Platform

---

## ⚖️ API Terms of Use

### **1. Developer Responsibilities**

**As a developer working with this API, you agree to:**

✅ **Code Quality**
- Write clean, maintainable code
- Follow Java coding standards
- Document all methods and classes
- Write unit tests for new features
- Conduct code reviews

✅ **Security First**
- Never commit sensitive data (API keys, passwords)
- Use environment variables for secrets
- Implement proper authentication
- Validate all inputs
- Prevent SQL injection

✅ **Data Protection**
- Encrypt sensitive data
- Hash passwords properly (BCrypt)
- Secure API endpoints
- Implement rate limiting
- Log security events

✅ **Performance**
- Optimize database queries
- Implement caching where appropriate
- Monitor API response times
- Handle errors gracefully
- Scale efficiently

---

### **2. API Access Control**

**Authentication Levels:**

| Role | Access | Endpoints |
|------|--------|-----------|
| **USER** | Standard user access | Profile, referrals, withdrawals, orders |
| **ADMIN** | Administrative access | All user endpoints + admin functions |
| **SYSTEM** | Internal services | Background jobs, scheduled tasks |

**Security Rules:**
- ❌ Never expose admin endpoints publicly
- ❌ Never disable authentication for testing
- ✅ Always use HTTPS in production
- ✅ Implement JWT token expiration
- ✅ Rotate secrets regularly

---

### **3. Data Handling**

**Sensitive Data Types:**

| Data Type | Storage | Transmission | Access |
|-----------|---------|--------------|--------|
| Passwords | BCrypt hashed | Never transmitted | Never visible |
| Bank details | Encrypted | SSL/TLS only | Admin + owner |
| API keys | Environment vars | Encrypted | System only |
| JWT tokens | Signed | HTTPS only | User session |
| PII | Database | Encrypted | Authorized only |

**Compliance Requirements:**
- ✅ GDPR principles (data minimization)
- ✅ Indian IT Act, 2000
- ✅ RBI payment guidelines
- ✅ MLM regulations compliance

---

### **4. API Rate Limiting**

**Current Limits:**

| Endpoint Type | Rate Limit | Time Window |
|---------------|------------|-------------|
| Authentication | 5 requests | Per minute |
| User operations | 60 requests | Per minute |
| Admin operations | 100 requests | Per minute |
| Payment processing | 10 requests | Per minute |

**Exceeding Limits:**
- Returns HTTP 429 (Too Many Requests)
- Retry-After header provided
- Temporary IP blocking (severe cases)

---

### **5. Error Handling**

**Standard Error Response Format:**

```json
{
  "success": false,
  "error": "Error type",
  "message": "Human-readable error message",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/users/register"
}
```

**HTTP Status Codes:**

| Code | Meaning | When to Use |
|------|---------|-------------|
| 200 | OK | Successful operation |
| 201 | Created | Resource created successfully |
| 400 | Bad Request | Invalid input data |
| 401 | Unauthorized | Authentication required |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Duplicate resource |
| 500 | Server Error | Internal server error |

---

## 📖 Developer Guide

### **1. Project Structure**

```
asbackend/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── controller/      # REST endpoints
│   │   │   ├── service/         # Business logic
│   │   │   ├── repository/      # Database access
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── dto/             # Data transfer objects
│   │   │   ├── config/          # Configuration classes
│   │   │   └── security/        # Security configuration
│   │   └── resources/
│   │       ├── application.properties  # Config
│   │       └── application-prod.properties
│   └── test/                    # Unit tests
├── pom.xml                      # Maven dependencies
└── Dockerfile                   # Docker configuration
```

---

### **2. Key Components**

#### **A. User Registration & Authentication**

**Registration Flow:**

```java
// UserRegistrationService.java

public String registerOrSendOtp(Users user) {
    // 1. Validate input
    validateEmail(user.getEmail());
    validatePhoneNumber(user.getPhoneNumber());
    validatePassword(user.getPassword());
    
    // 2. Check duplicates
    checkEmailDuplicate(user.getEmail());
    checkPhoneDuplicate(user.getPhoneNumber());
    
    // 3. Validate referral code (if provided)
    validateReferralCode(user.getReferredByCode());
    
    // 4. Create pending user
    PendingUser pendingUser = createPendingUser(user);
    
    // 5. Send OTP
    sendOtp(user.getEmail());
    
    return "OTP sent successfully";
}
```

**Validation Rules:**
- ✅ Email: Valid format, not duplicate
- ✅ Phone: Exactly 10 digits, not duplicate
- ✅ Password: 6-20 characters
- ✅ Referral code: Optional but must be valid

**OTP Verification:**

```java
public Users verifyOtpAndRegister(String email, String otp) {
    // 1. Verify OTP
    OtpVerification otpVerif = validateOtp(email, otp);
    
    // 2. Get pending user
    PendingUser pending = getPendingUser(email);
    
    // 3. Create actual user
    Users user = createUserFromPending(pending);
    
    // 4. Set default tier & level
    user.setTier(getBronzeTier());
    user.setLevel(getLevel1());
    
    // 5. Create wallet
    createWallet(user);
    
    // 6. Handle referral
    if (user.getReferredByCode() != null) {
        linkReferrer(user);
    }
    
    return user;
}
```

---

#### **B. MLM Commission System**

**Commission Calculation:**

```java
// MLMCommissionService.java

public void calculateAndDistributeCommission(Users newUser) {
    // 1. Get referrer (direct upline)
    Users referrer = newUser.getReferredByUser();
    if (referrer == null) return;
    
    // 2. Calculate direct commission
    double directCommission = calculateDirectCommission(referrer);
    createCommission(referrer, newUser, directCommission, "DIRECT");
    
    // 3. Calculate indirect commissions (up the chain)
    Users currentUpline = referrer.getReferredByUser();
    int level = 1;
    
    while (currentUpline != null && level <= getMaxLevel(currentUpline)) {
        double indirectCommission = calculateIndirectCommission(
            currentUpline, level
        );
        createCommission(
            currentUpline, newUser, indirectCommission, "INDIRECT"
        );
        
        currentUpline = currentUpline.getReferredByUser();
        level++;
    }
}
```

**Commission Rates:**

```java
private double calculateDirectCommission(Users user) {
    String tierName = user.getTier().getName();
    double activationFee = 1000.0;
    
    return switch (tierName) {
        case "BRONZE" -> activationFee * 0.10;  // 10%
        case "SILVER" -> activationFee * 0.15;  // 15%
        case "GOLD" -> activationFee * 0.20;    // 20%
        default -> 0.0;
    };
}
```

---

#### **C. Tier & Level Progression**

**Tier Upgrade Logic:**

```java
// TierService.java

public void checkAndUpgradeTier(Users user) {
    int paidReferralCount = countPaidReferrals(user);
    
    // Bronze → Silver: 25 paid referrals
    if (user.getTier().getName().equals("BRONZE") 
        && paidReferralCount >= 25) {
        upgradeTier(user, "SILVER");
    }
    
    // Silver → Gold: 75 paid referrals
    if (user.getTier().getName().equals("SILVER") 
        && paidReferralCount >= 75) {
        upgradeTier(user, "GOLD");
    }
}

private void upgradeTier(Users user, String newTierName) {
    Tier newTier = tierRepository.findByName(newTierName);
    user.setTier(newTier);
    user.setLevel(getLevel1(newTier));
    userRepository.save(user);
    
    // Notify user
    sendTierUpgradeNotification(user, newTierName);
}
```

---

#### **D. Reward System**

**Reward Eligibility:**

```java
// UserRewardService.java

public List<UserRewardDTO> getAvailableRewards(Long userId) {
    Users user = userRepository.findById(userId).orElseThrow();
    
    // Count ONLY paid referrals
    int paidReferralCount = countPaidReferrals(user);
    
    // Get user's rewards
    List<UserReward> userRewards = user.getUserRewards();
    
    // Filter: unclaimed + eligible
    return userRewards.stream()
        .filter(reward -> !reward.getIsClaimed())
        .filter(reward -> 
            paidReferralCount >= reward.getLevel().getRequiredReferrals()
        )
        .map(this::toDTO)
        .toList();
}
```

**Claiming Rewards:**

```java
public UserRewardDTO claimReward(Long userId, Long rewardId) {
    UserReward reward = userRewardRepository.findById(rewardId)
        .orElseThrow();
    
    // Verify ownership
    if (!reward.getUser().getUserId().equals(userId)) {
        throw new UnauthorizedException("Not your reward");
    }
    
    // Verify eligibility
    int paidReferrals = countPaidReferrals(reward.getUser());
    if (paidReferrals < reward.getLevel().getRequiredReferrals()) {
        throw new BadRequestException("Not eligible yet");
    }
    
    // Mark as claimed
    reward.setIsClaimed(true);
    reward.setClaimedAt(LocalDateTime.now());
    userRewardRepository.save(reward);
    
    // Credit to wallet
    creditRewardToWallet(reward);
    
    return toDTO(reward);
}
```

---

#### **E. Withdrawal Processing**

**Creating Withdrawal Request:**

```java
// WithdrawalService.java

public Withdrawal createWithdrawalRequest(WithdrawalRequest request) {
    Users user = userRepository.findById(request.getUserId())
        .orElseThrow();
    
    // 1. Validate amount
    if (request.getAmount() < 100) {
        throw new BadRequestException("Minimum withdrawal: ₹100");
    }
    
    // 2. Check available balance
    BigDecimal availableBalance = getAvailableBalance(user);
    if (availableBalance.compareTo(request.getAmount()) < 0) {
        throw new BadRequestException("Insufficient balance");
    }
    
    // 3. Validate payment details
    validatePaymentDetails(request);
    
    // 4. Create withdrawal
    Withdrawal withdrawal = new Withdrawal();
    withdrawal.setUser(user);
    withdrawal.setAmount(request.getAmount());
    withdrawal.setPaymentMethod(request.getPaymentMethod());
    withdrawal.setAccountDetails(request.getAccountDetails());
    withdrawal.setStatus("PENDING");
    withdrawal.setCreatedAt(LocalDateTime.now());
    
    return withdrawalRepository.save(withdrawal);
}
```

**Admin Approval:**

```java
public Withdrawal approveWithdrawal(Long withdrawalId, Long adminId) {
    Withdrawal withdrawal = withdrawalRepository.findById(withdrawalId)
        .orElseThrow();
    
    // Verify still pending
    if (!withdrawal.getStatus().equals("PENDING")) {
        throw new BadRequestException("Already processed");
    }
    
    // Update status
    withdrawal.setStatus("APPROVED");
    withdrawal.setApprovedBy(adminId);
    withdrawal.setApprovedAt(LocalDateTime.now());
    withdrawalRepository.save(withdrawal);
    
    // Process payment (integrate with payment gateway)
    processPayment(withdrawal);
    
    // Update wallet
    deductFromWallet(withdrawal.getUser(), withdrawal.getAmount());
    
    // Notify user
    sendWithdrawalApprovalNotification(withdrawal);
    
    return withdrawal;
}
```

---

#### **F. Payment Integration (Razorpay)**

**Creating Payment Order:**

```java
// RazorpayService.java

public Map<String, Object> createActivationOrder(Long userId) {
    Users user = userRepository.findById(userId).orElseThrow();
    
    // Create Razorpay order
    JSONObject orderRequest = new JSONObject();
    orderRequest.put("amount", 100000);  // ₹1,000 in paise
    orderRequest.put("currency", "INR");
    orderRequest.put("receipt", "activation_" + userId);
    
    Order order = razorpayClient.orders.create(orderRequest);
    
    // Save order details
    savePaymentOrder(user, order);
    
    // Return order details for frontend
    Map<String, Object> response = new HashMap<>();
    response.put("orderId", order.get("id"));
    response.put("amount", order.get("amount"));
    response.put("currency", order.get("currency"));
    response.put("key", razorpayKeyId);
    
    return response;
}
```

**Verifying Payment:**

```java
public boolean verifyPayment(PaymentVerification verification) {
    // 1. Verify signature
    String signature = generateSignature(
        verification.getOrderId(),
        verification.getPaymentId()
    );
    
    if (!signature.equals(verification.getSignature())) {
        throw new PaymentException("Invalid signature");
    }
    
    // 2. Update user status
    Users user = userRepository.findById(verification.getUserId())
        .orElseThrow();
    user.setHasPaidActivation(true);
    user.setReferenceCode(generateReferenceCode());
    userRepository.save(user);
    
    // 3. Trigger commission calculation
    if (user.getReferredByUser() != null) {
        mlmCommissionService.calculateAndDistributeCommission(user);
    }
    
    // 4. Create wallet transaction
    createActivationTransaction(user);
    
    return true;
}
```

---

### **3. Database Schema**

**Key Tables:**

```sql
-- Users table
CREATE TABLE users (
    user_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number VARCHAR(10) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    reference_code VARCHAR(50) UNIQUE,
    referred_by_code VARCHAR(50),
    referred_by_user_id BIGINT,
    tier_id BIGINT,
    level_id BIGINT,
    has_paid_activation BOOLEAN DEFAULT FALSE,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    role VARCHAR(50) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (referred_by_user_id) REFERENCES users(user_id),
    FOREIGN KEY (tier_id) REFERENCES tiers(id),
    FOREIGN KEY (level_id) REFERENCES levels(id)
);

-- Commissions table
CREATE TABLE mlm_commissions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    referred_user_id BIGINT NOT NULL,
    commission_amount DECIMAL(10,2) NOT NULL,
    commission_type VARCHAR(50),
    commission_status VARCHAR(50) DEFAULT 'PENDING',
    level_depth INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (referred_user_id) REFERENCES users(user_id)
);

-- Withdrawals table
CREATE TABLE withdrawals (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(50),
    account_details TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    approved_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

---

### **4. API Endpoints**

#### **Authentication Endpoints**

```
POST /api/users/register
- Register new user
- Body: { name, email, phoneNumber, password, referredByCode }
- Returns: { message: "OTP sent" }

POST /api/users/verify-otp
- Verify OTP and complete registration
- Body: { email, otp }
- Returns: User object with JWT token

POST /api/users/login
- User login
- Body: { email, password }
- Returns: { token, user details }

POST /api/users/forgot-password
- Request password reset
- Body: { email }
- Returns: { message: "OTP sent" }
```

#### **User Endpoints**

```
GET /api/users/{userId}
- Get user details
- Auth: Required (USER)
- Returns: User profile

GET /api/users/{userId}/progress
- Get user MLM progress
- Auth: Required (USER)
- Returns: { tier, level, referrals, earnings }

GET /api/users/{userId}/referrals
- Get user's referral network
- Auth: Required (USER)
- Returns: List of referred users

PUT /api/users/{userId}/profile
- Update user profile
- Auth: Required (USER)
- Body: { name, phoneNumber, address }
```

#### **Commission Endpoints**

```
GET /api/commissions/user/{userId}
- Get user's commission history
- Auth: Required (USER)
- Returns: List of commissions

GET /api/commissions/user/{userId}/stats
- Get commission statistics
- Auth: Required (USER)
- Returns: { total, pending, approved, breakdown }
```

#### **Withdrawal Endpoints**

```
POST /api/withdrawals
- Create withdrawal request
- Auth: Required (USER)
- Body: { userId, amount, paymentMethod, accountDetails }

GET /api/withdrawals/user/{userId}
- Get user's withdrawal history
- Auth: Required (USER)
- Returns: List of withdrawals

GET /api/withdrawals/user/{userId}/{withdrawalId}
- Get specific withdrawal details
- Auth: Required (USER)
- Returns: Withdrawal object

PUT /api/withdrawals/{withdrawalId}/approve
- Approve withdrawal (Admin only)
- Auth: Required (ADMIN)
- Returns: Updated withdrawal

PUT /api/withdrawals/{withdrawalId}/reject
- Reject withdrawal (Admin only)
- Auth: Required (ADMIN)
- Body: { reason }
```

#### **Reward Endpoints**

```
GET /api/rewards/user/{userId}/available
- Get available rewards
- Auth: Required (USER)
- Returns: List of claimable rewards

POST /api/rewards/user/{userId}/claim/{rewardId}
- Claim a reward
- Auth: Required (USER)
- Returns: Updated reward status
```

---

## 🔒 Security Guidelines

### **1. Environment Variables**

**Required Variables:**

```properties
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://host:port/database
SPRING_DATASOURCE_USERNAME=username
SPRING_DATASOURCE_PASSWORD=password

# JWT
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION=86400000

# Razorpay
RAZORPAY_KEY_ID=rzp_live_xxxxx
RAZORPAY_KEY_SECRET=xxxxx

# Email
SPRING_MAIL_USERNAME=your-email@gmail.com
SPRING_MAIL_PASSWORD=app-password

# Admin
ADMIN_EMAIL=admin@cqwealth.com
ADMIN_PASSWORD=secure-password
```

**Security Rules:**
- ❌ Never commit .env files
- ❌ Never hardcode secrets
- ✅ Use Railway environment variables
- ✅ Rotate secrets regularly
- ✅ Use strong passwords

---

### **2. Input Validation**

**Always Validate:**

```java
// Email validation
String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
if (!email.matches(emailRegex)) {
    throw new IllegalArgumentException("Invalid email format");
}

// Phone validation
if (!phoneNumber.matches("^[0-9]{10}$")) {
    throw new IllegalArgumentException("Phone must be 10 digits");
}

// Password validation
if (password.length() < 6 || password.length() > 20) {
    throw new IllegalArgumentException("Password must be 6-20 characters");
}

// Amount validation
if (amount.compareTo(BigDecimal.ZERO) <= 0) {
    throw new IllegalArgumentException("Amount must be positive");
}
```

---

### **3. SQL Injection Prevention**

**Use JPA/Hibernate:**

```java
// ✅ GOOD: Using JPA repository
Optional<Users> findByEmail(String email);

// ✅ GOOD: Using @Query with parameters
@Query("SELECT u FROM Users u WHERE u.email = :email")
Optional<Users> findUserByEmail(@Param("email") String email);

// ❌ BAD: Never use string concatenation
String query = "SELECT * FROM users WHERE email = '" + email + "'";
```

---

### **4. Authentication & Authorization**

**JWT Implementation:**

```java
// Generate token
public String generateToken(Users user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("userId", user.getUserId());
    claims.put("email", user.getEmail());
    claims.put("role", user.getRole());
    
    return Jwts.builder()
        .setClaims(claims)
        .setSubject(user.getEmail())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
        .signWith(SignatureAlgorithm.HS512, jwtSecret)
        .compact();
}

// Validate token
public boolean validateToken(String token) {
    try {
        Jwts.parser()
            .setSigningKey(jwtSecret)
            .parseClaimsJws(token);
        return true;
    } catch (Exception e) {
        return false;
    }
}
```

**Role-Based Access:**

```java
@PreAuthorize("hasRole('ADMIN')")
@PutMapping("/withdrawals/{id}/approve")
public ResponseEntity<?> approveWithdrawal(@PathVariable Long id) {
    // Only admins can access
}

@PreAuthorize("hasRole('USER')")
@GetMapping("/users/{userId}/profile")
public ResponseEntity<?> getProfile(@PathVariable Long userId) {
    // Only authenticated users can access
}
```

---

## ✅ Best Practices

### **1. Code Organization**

**Follow MVC Pattern:**

```
Controller → Service → Repository → Database
     ↓          ↓          ↓
   REST      Business   Data Access
  Endpoint    Logic      Layer
```

**Responsibilities:**
- **Controller:** Handle HTTP requests/responses
- **Service:** Business logic and validation
- **Repository:** Database operations
- **Entity:** Database table mapping
- **DTO:** Data transfer between layers

---

### **2. Error Handling**

**Global Exception Handler:**

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleValidationError(
        IllegalArgumentException ex
    ) {
        return ResponseEntity.badRequest()
            .body(Map.of("error", ex.getMessage()));
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeError(
        RuntimeException ex
    ) {
        return ResponseEntity.status(409)
            .body(Map.of("error", ex.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericError(Exception ex) {
        return ResponseEntity.status(500)
            .body(Map.of("error", "Internal server error"));
    }
}
```

---

### **3. Logging**

**Use SLF4J:**

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {
    private static final Logger log = 
        LoggerFactory.getLogger(UserService.class);
    
    public Users createUser(Users user) {
        log.info("Creating user: {}", user.getEmail());
        try {
            Users saved = userRepository.save(user);
            log.info("User created successfully: {}", saved.getUserId());
            return saved;
        } catch (Exception e) {
            log.error("Error creating user: {}", e.getMessage(), e);
            throw e;
        }
    }
}
```

**Log Levels:**
- **ERROR:** Critical issues requiring immediate attention
- **WARN:** Potential problems
- **INFO:** Important business events
- **DEBUG:** Detailed debugging information
- **TRACE:** Very detailed debugging

---

### **4. Testing**

**Unit Tests:**

```java
@SpringBootTest
class UserServiceTest {
    
    @Autowired
    private UserService userService;
    
    @MockBean
    private UserRepository userRepository;
    
    @Test
    void testCreateUser() {
        // Arrange
        Users user = new Users();
        user.setEmail("test@example.com");
        user.setPhoneNumber("9876543210");
        
        when(userRepository.save(any())).thenReturn(user);
        
        // Act
        Users created = userService.createUser(user);
        
        // Assert
        assertNotNull(created);
        assertEquals("test@example.com", created.getEmail());
        verify(userRepository, times(1)).save(any());
    }
}
```

---

### **5. Performance Optimization**

**Database Queries:**

```java
// ✅ GOOD: Fetch only needed data
@Query("SELECT new UserDTO(u.userId, u.name, u.email) FROM Users u")
List<UserDTO> findAllUsersLight();

// ✅ GOOD: Use pagination
Page<Users> findAll(Pageable pageable);

// ❌ BAD: Fetch all data
List<Users> findAll();  // Avoid for large datasets
```

**Caching:**

```java
@Cacheable("users")
public Users getUserById(Long id) {
    return userRepository.findById(id).orElseThrow();
}

@CacheEvict(value = "users", key = "#user.userId")
public Users updateUser(Users user) {
    return userRepository.save(user);
}
```

---

## 📞 Support & Resources

### **Documentation:**
- Spring Boot Docs: https://spring.io/projects/spring-boot
- Razorpay API: https://razorpay.com/docs/api/
- PostgreSQL: https://www.postgresql.org/docs/

### **Contact:**
- Technical Lead: tech@cqwealth.com
- DevOps: devops@cqwealth.com
- Security: security@cqwealth.com

---

**Last Updated:** January 2025

**Document Version:** 1.0

**For Developer Use Only**

