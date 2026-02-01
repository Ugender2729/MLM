package com.example.demo.repository;

import com.example.demo.entity.TermsAndConditions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TermsAndConditionsRepository extends JpaRepository<TermsAndConditions, Long> {
    
    Optional<TermsAndConditions> findByTypeAndIsActiveTrue(String type);
    
    List<TermsAndConditions> findByType(String type);
    
    List<TermsAndConditions> findByIsActiveTrue();
}

