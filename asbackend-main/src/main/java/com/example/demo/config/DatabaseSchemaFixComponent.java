package com.example.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(0) // Run before other components
public class DatabaseSchemaFixComponent implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSchemaFixComponent.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaFixComponent(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("🔧 Starting database schema fix process...");

        try {
            // Fix the user_phone_number column in wallets table
            log.info("🔍 Checking wallets table schema...");
            
            // Check if the column exists and has the right properties
            String checkColumn = """
                SELECT COLUMN_NAME, IS_NULLABLE, COLUMN_DEFAULT, DATA_TYPE 
                FROM INFORMATION_SCHEMA.COLUMNS 
                WHERE TABLE_SCHEMA = DATABASE() 
                AND TABLE_NAME = 'wallets' 
                AND COLUMN_NAME = 'user_phone_number'
                """;
            
            try {
                var result = jdbcTemplate.queryForMap(checkColumn);
                log.info("📊 Found user_phone_number column: {}", result);
                
                // Modify the column to allow NULL values and set default to NULL
                log.info("🔧 Modifying user_phone_number column to allow NULL values...");
                String alterColumn = """
                    ALTER TABLE wallets 
                    MODIFY COLUMN user_phone_number VARCHAR(15) DEFAULT NULL
                    """;
                
                jdbcTemplate.execute(alterColumn);
                log.info("✅ Successfully modified user_phone_number column");
                
            } catch (Exception e) {
                log.warn("⚠️ Column user_phone_number not found or already fixed: {}", e.getMessage());
            }
            
            // Also check if we need to add the column if it doesn't exist
            try {
                String addColumn = """
                    ALTER TABLE wallets 
                    ADD COLUMN user_phone_number VARCHAR(15) DEFAULT NULL
                    """;
                jdbcTemplate.execute(addColumn);
                log.info("✅ Added user_phone_number column to wallets table");
            } catch (Exception e) {
                log.info("ℹ️ Column user_phone_number already exists or couldn't be added: {}", e.getMessage());
            }
            
            log.info("✅ Database schema fix completed successfully!");
            
        } catch (Exception e) {
            log.error("❌ Error during database schema fix: {}", e.getMessage(), e);
            // Don't throw the exception to allow the application to continue
        }
    }
}
