package com.example.demo.controller;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.OrderItemDTO;
import com.example.demo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Tag(name = "Test APIs", description = "Test the complete multi-level marketing flow")
public class TestController {

    private final OrderService orderService;

    @Operation(summary = "Test complete flow: Get initial products and create first order")
    @GetMapping("/initial-flow")
    public ResponseEntity<String> testInitialFlow() {
        return ResponseEntity.ok(
                "Multi-Level Marketing System Test Flow:\n\n" +
                        "1. Initial 4 Products (250rs each = 1000rs total):\n" +
                        "   - Starter Package (250rs)\n" +
                        "   - Growth Package (250rs)\n" +
                        "   - Success Package (250rs)\n" +
                        "   - Elite Package (250rs)\n\n" +
                        "2. User Registration:\n" +
                        "   - User registers with referral code (optional)\n" +
                        "   - Wallet, Tier, Level, Rewards created\n" +
                        "   - Referral code generated\n\n" +
                        "3. First Purchase (Required):\n" +
                        "   - User must buy all 4 initial products (1000rs)\n" +
                        "   - After purchase: isFirstOrder = false\n" +
                        "   - Tier and Level progress updated\n" +
                        "   - Referral rewards processed (50rs to referrer)\n\n" +
                        "4. Referral System:\n" +
                        "   - When referred user makes first purchase\n" +
                        "   - Referrer gets 50rs bonus (only if referrer already purchased initial 4 products)\n" +
                        "   - Progress tracking updated\n\n" +
                        "Test Endpoints:\n" +
                        "- GET /api/products - View all products\n" +
                        "- POST /api/orders - Create order\n" +
                        "- POST /api/orders/{orderId}/payment - Process payment\n" +
                        "- GET /api/orders/user/{userId} - View user orders\n");
    }

    @Operation(summary = "Create test order with all 4 initial products")
    @PostMapping("/create-initial-order")
    public ResponseEntity<OrderDTO> createInitialOrder(
            @RequestParam Long userId,
            @RequestParam String shippingAddress) {

        // Create order with all 4 initial products (250rs each)
        List<OrderItemDTO> orderItems = List.of(
                new OrderItemDTO(1L, 1), // Starter Package
                new OrderItemDTO(2L, 1), // Growth Package
                new OrderItemDTO(3L, 1), // Success Package
                new OrderItemDTO(4L, 1) // Elite Package
        );

        OrderDTO order = orderService.createOrder(userId, orderItems, shippingAddress);
        return ResponseEntity.ok(order);
    }

    @Operation(summary = "Process payment for test order")
    @PostMapping("/process-payment/{orderId}")
    public ResponseEntity<String> processTestPayment(@PathVariable Long orderId) {
        orderService.processPayment(orderId, "UPI");
        return ResponseEntity.ok("Payment processed successfully! Referral rewards and progress updated.");
    }

    @Operation(summary = "Get system status")
    @GetMapping("/status")
    public ResponseEntity<String> getSystemStatus() {
        return ResponseEntity.ok(
                "System Status: ACTIVE\n\n" +
                        "Features Implemented:\n" +
                        "- Product Management (4 initial products)\n" +
                        "- Order Management\n" +
                        "- Payment Processing\n" +
                        "- Referral System (50rs bonus after first purchase)\n" +
                        "- Tier & Level Progress Tracking\n" +
                        "- Wallet Management\n" +
                        "- User Registration with OTP\n" +
                        "- Email Verification\n" +
                        "- Login with Email+Password\n" +
                        "- Forgot Password & Reset Password\n" +
                        "- Admin Approval for Referral Bonuses\n" +
                        "- Referral Code Generation After First Purchase\n" +
                        "- Referral Eligibility Validation\n\n" +
                        "Ready for testing!\n");
    }

    @Operation(summary = "Test complete user flow")
    @GetMapping("/complete-flow")
    public ResponseEntity<String> getCompleteFlow() {
        return ResponseEntity.ok(
                "Complete Multi-Level Marketing Flow:\n\n" +
                        "1. USER REGISTRATION:\n" +
                        "   - User registers with email + password\n" +
                        "   - OTP sent to email for verification\n" +
                        "   - User verifies OTP\n" +
                        "   - Wallet created with zero balance\n" +
                        "   - Default tier (BRONZE) and level (1) assigned\n" +
                        "   - NO referral code generated yet\n\n" +
                        "2. FIRST PURCHASE (REQUIRED):\n" +
                        "   - User must buy all 4 initial products (1000rs total)\n" +
                        "   - After successful payment:\n" +
                        "     * isFirstOrder = false\n" +
                        "     * Referral code generated\n" +
                        "     * User can now refer others\n" +
                        "     * Referral rewards processed (if applicable)\n" +
                        "     * Tier/level progress updated\n\n" +
                        "3. REFERRAL SYSTEM:\n" +
                        "   - Only users with referral codes can refer others\n" +
                        "   - When referred user makes first purchase:\n" +
                        "     * Referrer gets 50rs bonus (PENDING admin approval)\n" +
                        "     * Referrer's referral count incremented\n" +
                        "     * Progress tracking updated\n\n" +
                        "4. ADMIN APPROVAL:\n" +
                        "   - Admin reviews pending referral bonuses\n" +
                        "   - Admin approves/rejects bonuses\n" +
                        "   - Approved bonuses credited to user wallets\n\n" +
                        "5. PROGRESS TRACKING:\n" +
                        "   - Users progress through tiers and levels\n" +
                        "   - Rewards unlocked based on referral count\n" +
                        "   - User can claim rewards when eligible\n\n" +
                        "Test Endpoints:\n" +
                        "- POST /api/users/register - Register user\n" +
                        "- POST /api/users/verify-otp - Verify OTP\n" +
                        "- POST /api/users/login - Login\n" +
                        "- POST /api/orders - Create order\n" +
                        "- POST /api/orders/{id}/payment - Process payment\n" +
                        "- GET /api/admin/pending-referral-bonuses - View pending bonuses\n" +
                        "- POST /api/admin/approve-referral-bonus/{id} - Approve bonus\n");
    }
}
