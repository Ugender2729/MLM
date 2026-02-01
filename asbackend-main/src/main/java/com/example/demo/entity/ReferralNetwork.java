package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "referral_networks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ReferralNetwork {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "referrer_user_id", nullable = false)
    private Long referrerUserId;
    
    @Column(name = "referred_user_id", nullable = false)
    private Long referredUserId;
    
    @Column(name = "referral_level", nullable = false)
    private Integer referralLevel; // 1 = direct, 2 = indirect, 3 = third level, etc.
    
    @Column(name = "commission_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercentage;
    
    @Column(name = "commission_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal commissionAmount;
    
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    @Column(name = "order_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal orderAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "commission_status", nullable = false)
    @Builder.Default
    private CommissionStatus commissionStatus = CommissionStatus.PENDING;
    
    @CreationTimestamp
    private Timestamp createdAt;
    
    @UpdateTimestamp
    private Timestamp updatedAt;
    
    public enum CommissionStatus {
        PENDING, PAID, CANCELLED
    }
}
