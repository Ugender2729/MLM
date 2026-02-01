package com.example.demo.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderDTO {
    private Long orderId;
    private String orderNumber;
    private Long userId;
    private BigDecimal subtotal;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private List<OrderItemDTO> items;
}


