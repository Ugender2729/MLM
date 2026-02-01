package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePaymentRequest {
    private BigDecimal amount;
    private String currency;
    private String receipt;
    private Long userId;
    private String description;
}
