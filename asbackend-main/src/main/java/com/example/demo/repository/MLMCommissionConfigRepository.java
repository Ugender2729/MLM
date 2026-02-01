package com.example.demo.repository;

import com.example.demo.entity.MLMCommissionConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MLMCommissionConfigRepository extends JpaRepository<MLMCommissionConfig, Long> {
    
    List<MLMCommissionConfig> findByTierNameAndLevelNumberAndIsActiveTrue(String tierName, Integer levelNumber);
    
    List<MLMCommissionConfig> findByTierNameAndIsActiveTrue(String tierName);
    
    List<MLMCommissionConfig> findByIsActiveTrue();
}





