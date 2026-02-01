package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

@Component
@Order(1) // Run early in startup process
public class DatabaseMigrationComponent implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🔧 Starting database migration checks...");
        
        try {
            // Check and add expires_at column to pending_users table
            addColumnIfNotExists("pending_users", "expires_at", "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP");
            
            // Check and add expires_at column to otp_verifications table  
            addColumnIfNotExists("otp_verifications", "expires_at", "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP");
            
            // Update existing records with proper expiry times
            updateExistingRecords();
            
            System.out.println("✅ Database migration checks completed successfully!");
            
        } catch (Exception e) {
            System.err.println("❌ Error during database migration: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void addColumnIfNotExists(String tableName, String columnName, String columnDefinition) {
        try {
            // Check if column exists
            boolean columnExists = columnExists(tableName, columnName);
            
            if (!columnExists) {
                System.out.println("🔧 Adding " + columnName + " column to " + tableName + " table...");
                String sql = "ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition;
                jdbcTemplate.execute(sql);
                System.out.println("✅ Added " + columnName + " column to " + tableName + " table");
            } else {
                System.out.println("✅ " + columnName + " column already exists in " + tableName + " table");
            }
        } catch (Exception e) {
            System.err.println("❌ Error adding column " + columnName + " to " + tableName + ": " + e.getMessage());
        }
    }
    
    private boolean columnExists(String tableName, String columnName) {
        try {
            Connection connection = jdbcTemplate.getDataSource().getConnection();
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, columnName);
            boolean exists = columns.next();
            columns.close();
            connection.close();
            return exists;
        } catch (Exception e) {
            System.err.println("❌ Error checking if column exists: " + e.getMessage());
            return false;
        }
    }
    
    private void updateExistingRecords() {
        try {
            // Update pending_users records
            int pendingUsersUpdated = jdbcTemplate.update(
                "UPDATE pending_users SET expires_at = DATE_ADD(created_at, INTERVAL 4 HOUR) WHERE expires_at = created_at"
            );
            if (pendingUsersUpdated > 0) {
                System.out.println("✅ Updated " + pendingUsersUpdated + " pending_users records with proper expiry times");
            }
            
            // Update otp_verifications records
            int otpRecordsUpdated = jdbcTemplate.update(
                "UPDATE otp_verifications SET expires_at = DATE_ADD(created_at, INTERVAL 10 MINUTE) WHERE expires_at = created_at"
            );
            if (otpRecordsUpdated > 0) {
                System.out.println("✅ Updated " + otpRecordsUpdated + " otp_verifications records with proper expiry times");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error updating existing records: " + e.getMessage());
        }
    }
}
