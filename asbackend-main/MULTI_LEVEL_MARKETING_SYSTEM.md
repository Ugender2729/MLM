# Multi-Level Marketing System

## Overview
A comprehensive multi-level marketing (MLM) system built with Spring Boot that includes product management, ordering, payment processing, and referral rewards.

## Key Features

### 🛍️ Product Management
- **4 Initial Products** (250rs each = 1000rs total):
  - Starter Package (250rs)
  - Growth Package (250rs) 
  - Success Package (250rs)
  - Elite Package (250rs)
- Product seeding on application startup
- Stock management and inventory tracking

### 👥 User Management
- User registration with OTP verification
- Unique referral code generation
- Wallet creation with initial balance
- Default tier (BRONZE) and level (1) assignment

### 🛒 Ordering System
- Complete order management
- Order items with quantity tracking
- Stock reduction on order placement
- Order status tracking (PENDING → CONFIRMED → SHIPPED → DELIVERED)

### 💳 Payment Processing
- Multiple payment methods (CASH, CARD, UPI, WALLET)
- Payment status tracking
- Order confirmation after successful payment

### 🎯 Referral System
- **50rs bonus** to referrer when referred user makes first purchase
- Referral tracking and rewards
- Progress updates after first purchase

### 📈 Progress Tracking
- Tier progression based on referrals
- Level advancement within tiers
- Reward distribution for achievements
- Automatic progress updates after first purchase

## System Flow

### 1. User Registration
```
User Registration → OTP Verification → Wallet Creation → Default Tier/Level Assignment
```

### 2. First Purchase (Required)
```
User must buy all 4 initial products (1000rs) → isFirstOrder = false → Progress Updates → Referral Rewards
```

### 3. Referral Rewards
```
Referred User makes first purchase → Referrer gets 50rs bonus → Progress tracking updated
```

## API Endpoints

### Product APIs
- `GET /api/products` - Get all active products
- `POST /api/products` - Create new product
- `GET /api/products/{id}` - Get product by ID
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

### Order APIs
- `POST /api/orders` - Create new order
- `POST /api/orders/{orderId}/payment` - Process payment
- `GET /api/orders/{orderId}` - Get order by ID
- `GET /api/orders/user/{userId}` - Get orders by user

### Test APIs
- `GET /api/test/initial-flow` - View complete system flow
- `POST /api/test/create-initial-order` - Create test order with all 4 products
- `POST /api/test/process-payment/{orderId}` - Process test payment
- `GET /api/test/status` - Get system status

### User APIs
- `POST /api/users/register` - Register new user
- `POST /api/users/verify-otp` - Verify OTP and complete registration
- `POST /api/users/login` - User login

## Database Schema

### Key Entities
- **Users**: User information, referral codes, tier/level assignment
- **Product**: Product details, pricing, stock management
- **Order**: Order information, status tracking
- **OrderItem**: Individual items in orders
- **Payment**: Payment details and status
- **Wallet**: User wallet with balance
- **WalletTransaction**: Transaction history
- **Referral**: Referral tracking and bonuses
- **Tier**: User tiers (BRONZE, SILVER, GOLD, etc.)
- **Level**: Levels within tiers
- **Reward**: Available rewards
- **UserReward**: User-specific rewards

## Configuration

### Application Properties
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/multi_level_markets
spring.datasource.username=root
spring.datasource.password=root
server.port=8081
```

### Database Setup
1. Create MySQL database: `multi_level_markets`
2. Run the application - tables will be created automatically
3. Initial data will be seeded on startup

## Testing the System

### 1. Start the Application
```bash
mvn spring-boot:run
```

### 2. Access Swagger UI
```
http://localhost:8081/swagger-ui.html
```

### 3. Test Complete Flow
1. Register a user with referral code
2. Create order with all 4 initial products
3. Process payment
4. Verify referral rewards and progress updates

### 4. Test Referral System
1. Register User A (referrer)
2. Register User B with User A's referral code
3. User B makes first purchase
4. Verify User A receives 50rs bonus

## Business Rules

### First Purchase Requirement
- Every user must purchase all 4 initial products (1000rs total)
- Only after first purchase: `isFirstOrder = false`
- Referral rewards only processed after first purchase
- Progress tracking only starts after first purchase

### Referral System
- Referrer gets 50rs when referred user completes first purchase
- Referral bonus added to referrer's wallet
- Transaction recorded in wallet history
- Referral record created for tracking

### Progress Tracking
- Tier and level progression based on referral count
- Rewards distributed for level achievements
- Automatic progress updates after first purchase

## Security Features
- JWT token-based authentication
- Password encryption with BCrypt
- OTP verification for registration
- Secure API endpoints

## Monitoring and Logging
- Swagger UI for API documentation
- Console logging for debugging
- Transaction history tracking
- Order status monitoring

## Future Enhancements
- Email notifications
- SMS integration
- Advanced reporting
- Admin dashboard
- Mobile app integration
- Advanced analytics

## Technical Stack
- **Backend**: Spring Boot 3.5.4
- **Database**: MySQL 8
- **Security**: Spring Security + JWT
- **Documentation**: Swagger/OpenAPI
- **Build Tool**: Maven
- **Java Version**: 21

## Getting Started

1. **Prerequisites**
   - Java 21
   - Maven 3.6+
   - MySQL 8.0+

2. **Setup Database**
   ```sql
   CREATE DATABASE multi_level_markets;
   ```

3. **Run Application**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access Application**
   - API: http://localhost:8081
   - Swagger UI: http://localhost:8081/swagger-ui.html

## Support
For questions or issues, please refer to the API documentation in Swagger UI or check the console logs for detailed error messages.


