package com.example.demo.controller;

import com.example.demo.entity.MLMCommissionConfig;
import com.example.demo.repository.MLMCommissionConfigRepository;
import com.example.demo.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@Tag(name = "System Settings", description = "MLM System configuration and settings management")
public class SettingsController {
    
    private final MLMCommissionConfigRepository commissionConfigRepository;
    private final AdminService adminService;
    
    @Operation(summary = "Get all MLM commission configurations", description = "Retrieve all commission settings organized by tier and level")
    @GetMapping("/commission-configs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllCommissionConfigs() {
        try {
            System.out.println("🔍 Fetching all MLM commission configurations...");
            
            List<MLMCommissionConfig> configs = commissionConfigRepository.findAll();
            System.out.println("📊 Found " + configs.size() + " commission configurations (including inactive)");
            
            // Organize by tier and level
            Map<String, Map<String, List<Map<String, Object>>>> organizedConfigs = new HashMap<>();
            
            for (MLMCommissionConfig config : configs) {
                String tierName = config.getTierName();
                String levelKey = "Level " + config.getLevelNumber();
                
                organizedConfigs.computeIfAbsent(tierName, k -> new HashMap<>())
                    .computeIfAbsent(levelKey, k -> new ArrayList<>())
                    .add(Map.of(
                        "id", config.getId(),
                        "commissionLevel", config.getCommissionLevel(),
                        "commissionPercentage", config.getCommissionPercentage(),
                        "maxCommissionLevels", config.getMaxCommissionLevels(),
                        "isActive", config.getIsActive()
                    ));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("configurations", organizedConfigs);
            response.put("totalConfigs", configs.size());
            response.put("tiers", organizedConfigs.keySet());
            
            System.out.println("✅ Returning organized commission configurations");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching commission configs: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch commission configurations: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update commission configuration", description = "Update a specific commission configuration")
    @PutMapping("/commission-configs/{configId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCommissionConfig(
            @PathVariable Long configId,
            @RequestBody Map<String, Object> request) {
        try {
            System.out.println("🔄 Updating commission config ID: " + configId);
            
            Optional<MLMCommissionConfig> configOpt = commissionConfigRepository.findById(configId);
            if (configOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            MLMCommissionConfig config = configOpt.get();
            
            // Update fields if provided
            if (request.containsKey("commissionPercentage")) {
                BigDecimal percentage = new BigDecimal(request.get("commissionPercentage").toString());
                config.setCommissionPercentage(percentage);
            }
            if (request.containsKey("maxCommissionLevels")) {
                Integer maxLevels = Integer.valueOf(request.get("maxCommissionLevels").toString());
                config.setMaxCommissionLevels(maxLevels);
            }
            if (request.containsKey("isActive")) {
                Boolean isActive = Boolean.valueOf(request.get("isActive").toString());
                config.setIsActive(isActive);
            }
            
            commissionConfigRepository.save(config);
            
            System.out.println("✅ Commission config " + configId + " updated successfully");
            return ResponseEntity.ok(Map.of(
                "message", "Commission configuration updated successfully",
                "configId", configId,
                "updatedConfig", Map.of(
                    "tierName", config.getTierName(),
                    "levelNumber", config.getLevelNumber(),
                    "commissionLevel", config.getCommissionLevel(),
                    "commissionPercentage", config.getCommissionPercentage(),
                    "maxCommissionLevels", config.getMaxCommissionLevels(),
                    "isActive", config.getIsActive()
                )
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error updating commission config: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update commission configuration: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Bulk update commission configurations", description = "Update multiple commission configurations at once")
    @PutMapping("/commission-configs/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> bulkUpdateCommissionConfigs(
            @RequestBody Map<String, Object> request) {
        try {
            System.out.println("🔄 Bulk updating commission configurations...");
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> updates = (List<Map<String, Object>>) request.get("updates");
            
            if (updates == null || updates.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No updates provided"));
            }
            
            int successCount = 0;
            int failureCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> update : updates) {
                try {
                    Long configId = Long.valueOf(update.get("configId").toString());
                    Optional<MLMCommissionConfig> configOpt = commissionConfigRepository.findById(configId);
                    
                    if (configOpt.isEmpty()) {
                        failureCount++;
                        errors.add("Config ID " + configId + " not found");
                        continue;
                    }
                    
                    MLMCommissionConfig config = configOpt.get();
                    
                    if (update.containsKey("commissionPercentage")) {
                        BigDecimal percentage = new BigDecimal(update.get("commissionPercentage").toString());
                        config.setCommissionPercentage(percentage);
                    }
                    if (update.containsKey("maxCommissionLevels")) {
                        Integer maxLevels = Integer.valueOf(update.get("maxCommissionLevels").toString());
                        config.setMaxCommissionLevels(maxLevels);
                    }
                    if (update.containsKey("isActive")) {
                        Boolean isActive = Boolean.valueOf(update.get("isActive").toString());
                        config.setIsActive(isActive);
                    }
                    
                    commissionConfigRepository.save(config);
                    successCount++;
                    
                } catch (Exception e) {
                    failureCount++;
                    errors.add("Error updating config: " + e.getMessage());
                }
            }
            
            System.out.println("✅ Bulk update completed: " + successCount + " successful, " + failureCount + " failed");
            return ResponseEntity.ok(Map.of(
                "message", "Bulk update completed",
                "successCount", successCount,
                "failureCount", failureCount,
                "errors", errors
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error in bulk update: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to bulk update commission configurations: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Initialize MLM commission configurations", description = "Initialize default MLM commission configurations")
    @PostMapping("/commission-configs/initialize")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> initializeCommissionConfigs() {
        try {
            System.out.println("🚀 Initializing MLM commission configurations...");
            
            String result = adminService.initializeMLMCommissionConfig();
            
            System.out.println("✅ MLM commission configurations initialized");
            return ResponseEntity.ok(Map.of(
                "message", "MLM commission configurations initialized successfully",
                "result", result
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing commission configs: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to initialize commission configurations: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get system statistics", description = "Get overall system statistics and configuration summary")
    @GetMapping("/system-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        try {
            System.out.println("📊 Fetching system statistics...");
            
            List<MLMCommissionConfig> allConfigs = commissionConfigRepository.findAll();
            List<MLMCommissionConfig> activeConfigs = commissionConfigRepository.findByIsActiveTrue();
            
            // Calculate statistics
            Map<String, Integer> tierCounts = new HashMap<>();
            Map<String, Integer> levelCounts = new HashMap<>();
            BigDecimal totalMaxPercentage = BigDecimal.ZERO;
            
            for (MLMCommissionConfig config : activeConfigs) {
                tierCounts.merge(config.getTierName(), 1, Integer::sum);
                levelCounts.merge("Level " + config.getLevelNumber(), 1, Integer::sum);
                totalMaxPercentage = totalMaxPercentage.add(config.getCommissionPercentage());
            }
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalConfigurations", allConfigs.size());
            stats.put("activeConfigurations", activeConfigs.size());
            stats.put("tierCounts", tierCounts);
            stats.put("levelCounts", levelCounts);
            stats.put("totalMaxPercentage", totalMaxPercentage);
            stats.put("averagePercentage", activeConfigs.isEmpty() ? BigDecimal.ZERO : 
                totalMaxPercentage.divide(BigDecimal.valueOf(activeConfigs.size()), 2, java.math.RoundingMode.HALF_UP));
            
            System.out.println("✅ System statistics calculated");
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching system stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch system statistics: " + e.getMessage()));
        }
    }
}
