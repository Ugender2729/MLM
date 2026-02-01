package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DatabaseConstraintFixComponent implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("🔧 Starting database constraint fix process...");
        
        try {
            // Step 1: Check if there are orphaned wallet records
            log.info("🔍 Checking for orphaned wallet records...");
            String checkOrphanedWallets = """
                SELECT COUNT(*) FROM wallets w 
                LEFT JOIN users u ON w.user_id = u.user_id 
                WHERE u.user_id IS NULL
                """;
            
            Integer orphanedCount = jdbcTemplate.queryForObject(checkOrphanedWallets, Integer.class);
            log.info("📊 Found {} orphaned wallet records", orphanedCount);
            
            if (orphanedCount > 0) {
                // Step 2: First delete orphaned wallet transactions
                log.info("🗑️ Deleting orphaned wallet transactions first...");
                String deleteOrphanedWalletTransactions = """
                    DELETE FROM wallet_transactions 
                    WHERE wallet_id IN (
                        SELECT w.id FROM wallets w 
                        LEFT JOIN users u ON w.user_id = u.user_id 
                        WHERE u.user_id IS NULL
                    )
                    """;
                
                int deletedTransactionCount = jdbcTemplate.update(deleteOrphanedWalletTransactions);
                log.info("✅ Deleted {} orphaned wallet transaction records", deletedTransactionCount);
                
                // Step 3: Now delete orphaned wallet records
                log.info("🗑️ Deleting orphaned wallet records...");
                String deleteOrphanedWallets = """
                    DELETE FROM wallets 
                    WHERE user_id NOT IN (SELECT user_id FROM users)
                    """;
                
                int deletedCount = jdbcTemplate.update(deleteOrphanedWallets);
                log.info("✅ Deleted {} orphaned wallet records", deletedCount);
            }
            
            // Step 4: Check if there are orphaned wallet transactions
            log.info("🔍 Checking for orphaned wallet transactions...");
            String checkOrphanedTransactions = """
                SELECT COUNT(*) FROM wallet_transactions wt 
                LEFT JOIN wallets w ON wt.wallet_id = w.id 
                WHERE w.id IS NULL
                """;
            
            Integer orphanedTransactionCount = jdbcTemplate.queryForObject(checkOrphanedTransactions, Integer.class);
            log.info("📊 Found {} orphaned wallet transaction records", orphanedTransactionCount);
            
            if (orphanedTransactionCount > 0) {
                // Step 5: Delete orphaned wallet transactions
                log.info("🗑️ Deleting orphaned wallet transaction records...");
                String deleteOrphanedTransactions = """
                    DELETE FROM wallet_transactions 
                    WHERE wallet_id NOT IN (SELECT id FROM wallets)
                    """;
                
                int deletedTransactionCount = jdbcTemplate.update(deleteOrphanedTransactions);
                log.info("✅ Deleted {} orphaned wallet transaction records", deletedTransactionCount);
            }
            
            // Step 6: Check if there are orphaned user rewards
            log.info("🔍 Checking for orphaned user rewards...");
            String checkOrphanedUserRewards = """
                SELECT COUNT(*) FROM user_rewards ur 
                LEFT JOIN users u ON ur.user_id = u.user_id 
                WHERE u.user_id IS NULL
                """;
            
            Integer orphanedUserRewardCount = jdbcTemplate.queryForObject(checkOrphanedUserRewards, Integer.class);
            log.info("📊 Found {} orphaned user reward records", orphanedUserRewardCount);
            
            if (orphanedUserRewardCount > 0) {
                // Step 7: Delete orphaned user rewards
                log.info("🗑️ Deleting orphaned user reward records...");
                String deleteOrphanedUserRewards = """
                    DELETE FROM user_rewards 
                    WHERE user_id NOT IN (SELECT user_id FROM users)
                    """;
                
                int deletedUserRewardCount = jdbcTemplate.update(deleteOrphanedUserRewards);
                log.info("✅ Deleted {} orphaned user reward records", deletedUserRewardCount);
            }
            
            // Step 8: Check if there are orphaned orders
            log.info("🔍 Checking for orphaned orders...");
            String checkOrphanedOrders = """
                SELECT COUNT(*) FROM orders o 
                LEFT JOIN users u ON o.user_id = u.user_id 
                WHERE u.user_id IS NULL
                """;
            
            Integer orphanedOrderCount = jdbcTemplate.queryForObject(checkOrphanedOrders, Integer.class);
            log.info("📊 Found {} orphaned order records", orphanedOrderCount);
            
            if (orphanedOrderCount > 0) {
                // Step 9: Delete orphaned orders
                log.info("🗑️ Deleting orphaned order records...");
                String deleteOrphanedOrders = """
                    DELETE FROM orders 
                    WHERE user_id NOT IN (SELECT user_id FROM users)
                    """;
                
                int deletedOrderCount = jdbcTemplate.update(deleteOrphanedOrders);
                log.info("✅ Deleted {} orphaned order records", deletedOrderCount);
            }
            
            // Step 10: Check if there are orphaned payments
            log.info("🔍 Checking for orphaned payments...");
            String checkOrphanedPayments = """
                SELECT COUNT(*) FROM payments p 
                LEFT JOIN users u ON p.user_id = u.user_id 
                WHERE u.user_id IS NULL
                """;
            
            Integer orphanedPaymentCount = jdbcTemplate.queryForObject(checkOrphanedPayments, Integer.class);
            log.info("📊 Found {} orphaned payment records", orphanedPaymentCount);
            
            if (orphanedPaymentCount > 0) {
                // Step 11: Delete orphaned payments
                log.info("🗑️ Deleting orphaned payment records...");
                String deleteOrphanedPayments = """
                    DELETE FROM payments 
                    WHERE user_id NOT IN (SELECT user_id FROM users)
                    """;
                
                int deletedPaymentCount = jdbcTemplate.update(deleteOrphanedPayments);
                log.info("✅ Deleted {} orphaned payment records", deletedPaymentCount);
            }
            
            // Step 12: Verify database integrity
            log.info("🔍 Verifying database integrity...");
            String verifyIntegrity = """
                SELECT 
                    (SELECT COUNT(*) FROM users) as user_count,
                    (SELECT COUNT(*) FROM wallets) as wallet_count,
                    (SELECT COUNT(*) FROM wallet_transactions) as transaction_count,
                    (SELECT COUNT(*) FROM user_rewards) as user_reward_count,
                    (SELECT COUNT(*) FROM orders) as order_count,
                    (SELECT COUNT(*) FROM payments) as payment_count
                """;
            
            jdbcTemplate.queryForMap(verifyIntegrity).forEach((key, value) -> {
                log.info("📊 {}: {}", key, value);
            });
            
            log.info("✅ Database constraint fix completed successfully!");
            
        } catch (Exception e) {
            log.error("❌ Error during database constraint fix: {}", e.getMessage(), e);
            throw e;
        }
    }
}
