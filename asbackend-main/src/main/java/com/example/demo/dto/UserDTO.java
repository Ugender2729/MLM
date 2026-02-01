package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * DTO for User data transfer with pagination support
 * Optimized to reduce payload size and improve performance
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String status;
    private String referenceCode;
    private String referredByCode;
    private Integer referralCount;
    private String tier;
    private String level;
    private Integer levelNumber;
    private String role;
    private Boolean hasPaidActivation;
    private Boolean isFirstOrder;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Optional fields for detailed view
    private Double walletBalance;
    private String referrerName;
    private String referrerEmail;
}

