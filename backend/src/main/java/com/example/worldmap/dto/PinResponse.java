package com.example.worldmap.dto;

import lombok.Data;

@Data
public class PinResponse {
    private Long id;
    private String countryCode;
    private String status;
    private String priority;
    private String notes;
}