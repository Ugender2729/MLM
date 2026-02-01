package com.example.demo.config;

import com.example.demo.entity.MLMCommissionConfig;
import com.example.demo.repository.MLMCommissionConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class MLMCommissionConfigInitializer implements CommandLineRunner {
    
    private final MLMCommissionConfigRepository commissionConfigRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (commissionConfigRepository.count() > 0) {
            log.info("MLM Commission configurations already exist, skipping initialization");
            return;
        }
        
        log.info("🚀 Initializing MLM Commission Configurations...");
        
        // BRONZE Tier Commission Structure
        createCommissionConfig("BRONZE", 1, 1, new BigDecimal("10.00"), 3); // 10% direct, 3 levels deep
        createCommissionConfig("BRONZE", 1, 2, new BigDecimal("5.00"), 3);  // 5% indirect
        createCommissionConfig("BRONZE", 1, 3, new BigDecimal("2.00"), 3);  // 2% third level
        
        createCommissionConfig("BRONZE", 2, 1, new BigDecimal("12.00"), 3); // Level 2: 12% direct
        createCommissionConfig("BRONZE", 2, 2, new BigDecimal("6.00"), 3);  // 6% indirect
        createCommissionConfig("BRONZE", 2, 3, new BigDecimal("3.00"), 3);  // 3% third level
        
        createCommissionConfig("BRONZE", 3, 1, new BigDecimal("15.00"), 3); // Level 3: 15% direct
        createCommissionConfig("BRONZE", 3, 2, new BigDecimal("8.00"), 3);  // 8% indirect
        createCommissionConfig("BRONZE", 3, 3, new BigDecimal("4.00"), 3);  // 4% third level
        
        createCommissionConfig("BRONZE", 4, 1, new BigDecimal("18.00"), 3); // Level 4: 18% direct
        createCommissionConfig("BRONZE", 4, 2, new BigDecimal("10.00"), 3); // 10% indirect
        createCommissionConfig("BRONZE", 4, 3, new BigDecimal("5.00"), 3);  // 5% third level
        
        // SILVER Tier Commission Structure (Higher rates, more levels)
        createCommissionConfig("SILVER", 1, 1, new BigDecimal("15.00"), 4); // 15% direct, 4 levels deep
        createCommissionConfig("SILVER", 1, 2, new BigDecimal("8.00"), 4);  // 8% indirect
        createCommissionConfig("SILVER", 1, 3, new BigDecimal("4.00"), 4);  // 4% third level
        createCommissionConfig("SILVER", 1, 4, new BigDecimal("2.00"), 4);  // 2% fourth level
        
        createCommissionConfig("SILVER", 2, 1, new BigDecimal("18.00"), 4); // Level 2: 18% direct
        createCommissionConfig("SILVER", 2, 2, new BigDecimal("10.00"), 4); // 10% indirect
        createCommissionConfig("SILVER", 2, 3, new BigDecimal("5.00"), 4);  // 5% third level
        createCommissionConfig("SILVER", 2, 4, new BigDecimal("3.00"), 4);  // 3% fourth level
        
        createCommissionConfig("SILVER", 3, 1, new BigDecimal("22.00"), 4); // Level 3: 22% direct
        createCommissionConfig("SILVER", 3, 2, new BigDecimal("12.00"), 4); // 12% indirect
        createCommissionConfig("SILVER", 3, 3, new BigDecimal("6.00"), 4);  // 6% third level
        createCommissionConfig("SILVER", 3, 4, new BigDecimal("4.00"), 4);  // 4% fourth level
        
        // GOLD Tier Commission Structure (Highest rates, most levels)
        createCommissionConfig("GOLD", 1, 1, new BigDecimal("20.00"), 5); // 20% direct, 5 levels deep
        createCommissionConfig("GOLD", 1, 2, new BigDecimal("12.00"), 5); // 12% indirect
        createCommissionConfig("GOLD", 1, 3, new BigDecimal("6.00"), 5);  // 6% third level
        createCommissionConfig("GOLD", 1, 4, new BigDecimal("3.00"), 5);  // 3% fourth level
        createCommissionConfig("GOLD", 1, 5, new BigDecimal("1.00"), 5);  // 1% fifth level
        
        createCommissionConfig("GOLD", 2, 1, new BigDecimal("25.00"), 5); // Level 2: 25% direct
        createCommissionConfig("GOLD", 2, 2, new BigDecimal("15.00"), 5); // 15% indirect
        createCommissionConfig("GOLD", 2, 3, new BigDecimal("8.00"), 5);  // 8% third level
        createCommissionConfig("GOLD", 2, 4, new BigDecimal("4.00"), 5);  // 4% fourth level
        createCommissionConfig("GOLD", 2, 5, new BigDecimal("2.00"), 5);  // 2% fifth level
        
        log.info("✅ MLM Commission configurations initialized successfully!");
        log.info("📊 Commission Structure Summary:");
        log.info("   🥉 BRONZE: 10-18% direct, 3 levels deep");
        log.info("   🥈 SILVER: 15-22% direct, 4 levels deep");
        log.info("   🥇 GOLD: 20-25% direct, 5 levels deep");
    }
    
    private void createCommissionConfig(String tierName, Integer levelNumber, Integer commissionLevel, 
                                      BigDecimal percentage, Integer maxLevels) {
        MLMCommissionConfig config = MLMCommissionConfig.builder()
                .tierName(tierName)
                .levelNumber(levelNumber)
                .commissionLevel(commissionLevel)
                .commissionPercentage(percentage)
                .maxCommissionLevels(maxLevels)
                .isActive(true)
                .build();
        
        commissionConfigRepository.save(config);
        log.debug("Created commission config: {} Level {} - Commission Level {}: {}%", 
                tierName, levelNumber, commissionLevel, percentage);
    }
}





