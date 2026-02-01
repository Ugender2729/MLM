package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Level;
import com.example.demo.entity.Tier;

import java.util.Optional;
import java.util.List;

public interface LevelRepository extends JpaRepository<Level, Long> {
    Optional<Level> findByTierAndLevelNumber(Tier tier, Integer levelNumber);
    List<Level> findByTierOrderByLevelNumberAsc(Tier tier);
    Optional<Level> findTopByRequiredReferralsLessThanEqualOrderByRequiredReferralsDesc(Integer referrals);
    
    // For reward cleanup - using custom queries to avoid property path issues
    @Query("SELECT l FROM Level l WHERE l.reward.rewardId = :rewardId")
    List<Level> findByRewardId(@Param("rewardId") Long rewardId);
    
    @Query("SELECT COUNT(l) FROM Level l WHERE l.reward.rewardId = :rewardId")
    long countByRewardId(@Param("rewardId") Long rewardId);
    
    @Modifying
    @Query("UPDATE Level l SET l.reward = NULL WHERE l.reward.rewardId = :rewardId")
    void updateRewardIdToNull(@Param("rewardId") Long rewardId);
}
