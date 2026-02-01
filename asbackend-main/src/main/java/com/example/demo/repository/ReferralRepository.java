package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Referral;

public interface ReferralRepository extends JpaRepository<Referral, Long> {
	 int countByReferrerPhoneNumber(String phoneNumber);
}


