package com.example.worldmap.dto;

import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String homeCountry;
    private String themeColor;
}