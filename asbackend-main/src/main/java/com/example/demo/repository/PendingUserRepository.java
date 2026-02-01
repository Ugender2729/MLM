package com.example.demo.repository;

import com.example.demo.entity.PendingUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PendingUserRepository extends JpaRepository<PendingUser, Long> {
    
    Optional<PendingUser> findByEmail(String email);
    Optional<PendingUser> findByPhoneNumber(String phoneNumber);
    
    void deleteByEmail(String email);
    
    // Delete expired pending users
    @Modifying
    @Query("DELETE FROM PendingUser p WHERE p.expiresAt < :currentTime")
    void deleteExpiredPendingUsers(@Param("currentTime") LocalDateTime currentTime);
    
    // Count expired pending users
    @Query("SELECT COUNT(p) FROM PendingUser p WHERE p.expiresAt < :currentTime")
    long countExpiredPendingUsers(@Param("currentTime") LocalDateTime currentTime);
}
