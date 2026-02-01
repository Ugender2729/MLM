package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TierDTO {
    private Long id;
    private String name;
    private String description;
}
