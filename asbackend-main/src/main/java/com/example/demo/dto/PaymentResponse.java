package com.example.demo.dto;

import lombok.Data;

@Data
public class PaymentResponse {
    private String orderId;
    private String razorpayOrderId;
    private String currency;
    private Integer amount;
    private String key;
    private String status;
    private String message;
}
