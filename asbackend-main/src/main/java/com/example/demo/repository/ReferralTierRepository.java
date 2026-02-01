package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ReferralTier;
import com.example.demo.entity.enums.TierType;

public interface ReferralTierRepository extends JpaRepository<ReferralTier, Long> {
    
	Optional<ReferralTier> findByTierName(TierType tierName);
	Optional<ReferralTier> findByReferrerPhoneNumber(String phoneNumber);
}
