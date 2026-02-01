// BACKEND FIX: Activation Payment Endpoint
// This fix ensures that activation payments properly set isFirstOrder = false
// and trigger commission calculations

// File: src/main/java/com/example/demo/service/RazorpayService.java
// Lines to modify: 165, 242

// BEFORE (Current Code):
// user.setHasPaidActivation(true);
// // Keep isFirstOrder as true - it will be set to false when user places their first order

// AFTER (Fixed Code):
// user.setHasPaidActivation(true);
// user.setIsFirstOrder(false); // FIX: Set to false after activation payment
// 
// // Generate referral code if user doesn't have one
// if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
//     user.setReferenceCode(generateReferenceCode());
//     System.out.println("🔗 Referral code generated: " + user.getReferenceCode());
// }
// 
// // Process referral rewards if user was referred by someone
// if (user.getReferredByUser() != null) {
//     Users referrer = user.getReferredByUser();
//     if (Boolean.FALSE.equals(referrer.getIsFirstOrder())) { // Referrer has completed first order
//         // Trigger commission calculation
//         try {
//             // Create a dummy order for commission calculation
//             Order commissionOrder = new Order();
//             commissionOrder.setUser(user);
//             commissionOrder.setTotalAmount(new BigDecimal("1000.00"));
//             commissionOrder.setStatus(OrderStatus.CONFIRMED);
//             
//             // Process referral rewards
//             processReferralRewards(user, commissionOrder);
//             System.out.println("✅ Commission processed for referrer: " + referrer.getEmail());
//         } catch (Exception e) {
//             System.err.println("❌ Error processing commission: " + e.getMessage());
//         }
//     }
// }

// Additional method to add to RazorpayService.java:
/*
private void processReferralRewards(Users user, Order order) {
    if (user.getReferredByUser() != null) {
        Users referrer = user.getReferredByUser();
        if (Boolean.FALSE.equals(referrer.getIsFirstOrder())) {
            // Update referral count
            referrer.setReferralCount(referrer.getReferralCount() + 1);
            userRepository.save(referrer);
            
            // Process MLM commissions
            try {
                mlmCommissionService.calculateAndDistributeCommissions(user, order);
                System.out.println("✅ MLM commissions calculated for referrer: " + referrer.getEmail());
            } catch (Exception e) {
                System.err.println("❌ Error calculating MLM commissions: " + e.getMessage());
                // Fallback to legacy referral bonus
                processLegacyReferralBonus(user, referrer);
            }
        }
    }
}

private void processLegacyReferralBonus(Users user, Users referrer) {
    try {
        Wallet wallet = walletRepository.findByUser(referrer)
                .orElseThrow(() -> new RuntimeException("Wallet not found for referrer"));

        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(BigDecimal.valueOf(100)); // Updated to match MLM commission amount
        txn.setType(TransactionType.REFERRAL_BONUS);
        txn.setStatus(TransactionStatus.PENDING);
        txn.setRemark("Referral bonus for user's first purchase: " + user.getPhoneNumber());
        txn.setMetaFromUserId(user.getUserId());
        walletTransactionRepository.save(txn);
        
        System.out.println("✅ Legacy referral bonus processed for referrer: " + referrer.getEmail());
    } catch (Exception e) {
        System.err.println("❌ Error processing legacy referral bonus: " + e.getMessage());
    }
}
*/

// SUMMARY OF CHANGES NEEDED:
// 1. In RazorpayService.java, change lines 165 and 242 to set isFirstOrder = false
// 2. Add referral code generation logic
// 3. Add commission processing logic
// 4. Add the processReferralRewards method
// 5. Add the processLegacyReferralBonus method

// This fix will ensure that:
// ✅ Activation payments properly set isFirstOrder = false
// ✅ Referral codes are generated after activation payment
// ✅ Commissions are calculated when referred users complete activation
// ✅ Referral counts are updated correctly
// ✅ The complete MLM flow works as expected
