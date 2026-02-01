package com.example.demo.dto;

import lombok.Data;

@Data
public class PaymentVerificationResponse {
    private boolean success;
    private String message;
    private String paymentId;
    private String orderId;
    private String status;
}
