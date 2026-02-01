package com.example.demo.repository;

import com.example.demo.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {
    Optional<Reward> findByRewardName(String rewardName);
    
    @Query("SELECT r FROM Reward r WHERE LOWER(r.rewardName) = LOWER(:rewardName)")
    Optional<Reward> findByRewardNameIgnoreCase(@Param("rewardName") String rewardName);
    
    List<Reward> findByRequiredReferrals(Integer requiredReferrals);
}
