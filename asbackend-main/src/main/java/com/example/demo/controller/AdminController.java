package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.service.AdminService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Admin APIs", description = "Admin operations for managing referral bonuses")
public class AdminController {

    private final AdminService adminService;

    // -------------------------------
    // GET PENDING REFERRAL BONUSES
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all pending referral bonus transactions")
    @GetMapping("/pending-referral-bonuses")
    public ResponseEntity<List<WalletTransaction>> getPendingReferralBonuses() {
        return ResponseEntity.ok(adminService.getPendingReferralBonuses());
    }

    // -------------------------------
    // APPROVE REFERRAL BONUS
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve a referral bonus transaction")
    @PostMapping("/approve-referral-bonus/{transactionId}")
    public ResponseEntity<String> approveReferralBonus(
            @PathVariable Long transactionId,
            @RequestParam Long adminId) {
        return ResponseEntity.ok(adminService.approveReferralBonus(transactionId, adminId));
    }

    // -------------------------------
    // REJECT REFERRAL BONUS
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject a referral bonus transaction")
    @PostMapping("/reject-referral-bonus/{transactionId}")
    public ResponseEntity<String> rejectReferralBonus(
            @PathVariable Long transactionId,
            @RequestParam Long adminId,
            @RequestParam String reason) {
        return ResponseEntity.ok(adminService.rejectReferralBonus(transactionId, adminId, reason));
    }

    // -------------------------------
    // GET ADMIN BY ID
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin by ID")
    @GetMapping("/{adminId}")
    public ResponseEntity<Users> getAdminById(@PathVariable Long adminId) {
        Optional<Users> admin = adminService.getAdminById(adminId);
        return admin.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // -------------------------------
    // GET ALL ADMINS
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all admins")
    @GetMapping
    public ResponseEntity<List<Users>> getAllAdmins() {
        return ResponseEntity.ok(adminService.getAllAdmins());
    }

    // -------------------------------
    // INITIALIZE MLM COMMISSION CONFIG
    // -------------------------------
    @Operation(summary = "Initialize MLM commission configurations")
    @PostMapping("/init-mlm-config")
    public ResponseEntity<String> initializeMLMConfig() {
        try {
            return ResponseEntity.ok(adminService.initializeMLMCommissionConfig());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to initialize MLM config: " + e.getMessage());
        }
    }

    // -------------------------------
    // GET CONSOLIDATED DASHBOARD STATISTICS
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get consolidated dashboard statistics", 
               description = "Get comprehensive statistics including orders, products, withdrawals, users, and system health")
    @GetMapping("/dashboard-statistics")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        try {
            System.out.println("📊 Fetching consolidated dashboard statistics...");
            Map<String, Object> statistics = adminService.getConsolidatedDashboardStatistics();
            System.out.println("✅ Dashboard statistics retrieved successfully");
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            System.err.println("❌ Error fetching dashboard statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch dashboard statistics: " + e.getMessage()));
        }
    }
}
