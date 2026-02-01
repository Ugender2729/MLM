package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "mlm_commission_configs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class MLMCommissionConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tier_name", nullable = false, length = 20)
    private String tierName; // BRONZE, SILVER, GOLD
    
    @Column(name = "level_number", nullable = false)
    private Integer levelNumber;
    
    @Column(name = "commission_level", nullable = false)
    private Integer commissionLevel; // 1 = direct, 2 = indirect, etc.
    
    @Column(name = "commission_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercentage;
    
    @Column(name = "max_commission_levels", nullable = false)
    private Integer maxCommissionLevels; // How many levels deep to pay commissions
    
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    // Example configurations:
    // BRONZE Level 1: 10% direct, 5% indirect, 2% third level (3 levels deep)
    // SILVER Level 1: 15% direct, 8% indirect, 4% third level, 2% fourth level (4 levels deep)
    // GOLD Level 1: 20% direct, 12% indirect, 6% third level, 3% fourth level, 1% fifth level (5 levels deep)
}
