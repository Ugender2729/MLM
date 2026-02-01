package com.example.demo.repository;

import com.example.demo.entity.UserReward;
import com.example.demo.entity.Users;
import com.example.demo.entity.Level;
import com.example.demo.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRewardRepository extends JpaRepository<UserReward, Long> {
    List<UserReward> findByUser(Users user);
    List<UserReward> findByIsClaimed(Boolean isClaimed);
    boolean existsByUserAndLevel(Users user, Level level);
    List<UserReward> findByReward(Reward reward);
    long countByReward(Reward reward);
    
    // For reward cleanup - using custom queries to avoid property path issues
    @Query("SELECT ur FROM UserReward ur WHERE ur.reward.rewardId = :rewardId")
    List<UserReward> findByRewardId(@Param("rewardId") Long rewardId);
    
    @Query("SELECT COUNT(ur) FROM UserReward ur WHERE ur.reward.rewardId = :rewardId")
    long countByRewardId(@Param("rewardId") Long rewardId);
    
    @Modifying
    @Query("DELETE FROM UserReward ur WHERE ur.reward.rewardId = :rewardId")
    void deleteByRewardId(@Param("rewardId") Long rewardId);
}
