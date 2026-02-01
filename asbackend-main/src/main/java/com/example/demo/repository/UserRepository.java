package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Users;
import com.example.demo.entity.Tier;
import com.example.demo.entity.Level;
import com.example.demo.entity.enums.Role;

public interface UserRepository extends JpaRepository<Users, Long> {
    
    Optional<Users> findByEmail(String email);
    Optional<Users> findByPhoneNumber(String phoneNumber);

    Optional<Users> findByReferenceCode(String referenceCode);
    Optional<Users> findByreferredByCode(String referredByCode);
    Users getUserByEmail(String email);
    List<Users> findByRole(Role role);
    
    // Count methods for tier statistics
    int countByTier(Tier tier);
    int countByLevel(Level level);
    
    // Count paid referrals to avoid lazy loading issues
    @Query("SELECT COUNT(u) FROM Users u WHERE u.referredByUser.userId = :userId AND u.hasPaidActivation = true")
    int countPaidReferralsByUserId(@Param("userId") Long userId);
    
    // ============================================
    // PHASE 1 OPTIMIZATION: PAGINATION SUPPORT
    // ============================================
    
    // Paginated queries for better performance
    Page<Users> findByStatus(String status, Pageable pageable);
    
    Page<Users> findByTier(Tier tier, Pageable pageable);
    
    @Query("SELECT u FROM Users u WHERE " +
           "LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.referenceCode) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Users> searchUsers(@Param("search") String search, Pageable pageable);
    
    // Advanced filtering with pagination
    @Query("SELECT u FROM Users u WHERE " +
           "(:status IS NULL OR u.status = :status) AND " +
           "(:tierName IS NULL OR u.tier.name = :tierName) AND " +
           "(:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Users> findByFilters(
        @Param("status") String status,
        @Param("tierName") String tierName,
        @Param("search") String search,
        Pageable pageable
    );

}


