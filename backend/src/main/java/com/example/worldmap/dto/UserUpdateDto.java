package com.example.worldmap.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserUpdateDto {

    @Pattern(regexp = "^[A-Z]{2}$", message = "homeCountry must be ISO-3166-1 alpha-2")
    private String homeCountry;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "themeColor must be hex like #00E5FF")
    private String themeColor;
}