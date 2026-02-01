package com.example.demo.dto;
import java.math.BigDecimal;

import lombok.Data;

@Data
public class UsersDTO {
    private Long userId;
    private String name;
    private String email;
    private String referenceCode;
    private int referralCount;
    private Boolean isFirstOrder;
    private BigDecimal walletBalance;
}
