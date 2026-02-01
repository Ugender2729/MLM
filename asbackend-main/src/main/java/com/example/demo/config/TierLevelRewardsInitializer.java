package com.example.demo.config;

import com.example.demo.entity.*;
import com.example.demo.entity.enums.RewardType;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TierLevelRewardsInitializer implements CommandLineRunner {

    private final TierRepository tierRepo;
    private final LevelRepository levelRepo;
    private final RewardRepository rewardRepo;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 Starting TierLevelRewardsInitializer...");
        
        if (tierRepo.count() > 0) {
            System.out.println("✅ Tiers already exist, skipping initialization");
            return; // already seeded
        }

        System.out.println("📊 Creating tiers, levels, and rewards...");

        // ----- Tiers -----
        Tier bronze = tierRepo.save(Tier.builder().name("BRONZE").description("entry tier").build());
        Tier silver = tierRepo.save(Tier.builder().name("SILVER").description("mid tier").build());
        Tier gold   = tierRepo.save(Tier.builder().name("GOLD").description("top tier").build());
        System.out.println("✅ Created 3 tiers: BRONZE, SILVER, GOLD");

        // ----- Levels + Rewards -----
        System.out.println("🎯 Creating Bronze tier levels...");
        createLevelWithReward(bronze, 1, 50, "Earbuds",RewardType.GIFT, 3000.0);
        createLevelWithReward(bronze, 2, 100, "Watch", RewardType.GIFT, 7000.0);
        createLevelWithReward(bronze, 3, 250, "TAB", RewardType.GIFT, 15000.0);
        createLevelWithReward(bronze, 4, 600, "Smart Watch", RewardType.GIFT, 30000.0);

        System.out.println("🎯 Creating Silver tier levels...");
        createLevelWithReward(silver, 1, 1300, "Camera", RewardType.GIFT, 60000.0);
        createLevelWithReward(silver, 2, 4000, "Royal Enfield", RewardType.GIFT, 200000.0);
        createLevelWithReward(silver, 3, 10000, "MacBook", RewardType.GIFT, 300000.0);

        System.out.println("🎯 Creating Gold tier levels...");
        createLevelWithReward(gold, 1, 80000, "2BHK", RewardType.GIFT, 6500000.0);
        createLevelWithReward(gold, 2, 300000, "1.5CR", RewardType.CASH, 6500000.0);
        
        System.out.println("🎉 TierLevelRewardsInitializer completed successfully!");
        System.out.println("📊 Total tiers created: " + tierRepo.count());
        System.out.println("📊 Total levels created: " + levelRepo.count());
        System.out.println("📊 Total rewards created: " + rewardRepo.count());
    }

    private void createLevelWithReward(Tier tier, int levelNo, int requiredRefs,
                                       String rewardName, RewardType rewardType, Double rewardValue) {
        try {
            // Create reward first
            Reward reward = rewardRepo.save(
                    Reward.builder()
                            .rewardName(rewardName)
                            .name(rewardName) // Add the required name field
                            .rewardType(rewardType)
                            .rewardValue(rewardValue)
                            .build()
            );
            System.out.println("  ✅ Created reward: " + rewardName + " (₹" + rewardValue + ")");

            // Create level and associate reward
            levelRepo.save(
                    Level.builder()
                            .tier(tier)
                            .levelNumber(levelNo)
                            .reward(reward)
                            .requiredReferrals(requiredRefs)
                            .build()
            );
            System.out.println("  ✅ Created level: " + tier.getName() + " L" + levelNo + " (requires " + requiredRefs + " referrals)");

        } catch (Exception e) {
            System.err.println("❌ Error creating level/reward for " + tier.getName() + " L" + levelNo + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
