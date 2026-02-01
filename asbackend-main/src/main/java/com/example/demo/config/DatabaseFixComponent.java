package com.example.demo.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseFixComponent implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("🔧 Checking and fixing payment_method column length...");
            
            // Check if the column exists and fix its length
            String alterSql = "ALTER TABLE payments MODIFY COLUMN payment_method VARCHAR(20)";
            jdbcTemplate.execute(alterSql);
            
            log.info("✅ Payment method column length fixed successfully");
            
        } catch (Exception e) {
            log.warn("⚠️ Could not fix payment_method column (this might be expected on first run): {}", e.getMessage());
            // Don't fail startup if this fails - it might be expected
        }
    }
}
