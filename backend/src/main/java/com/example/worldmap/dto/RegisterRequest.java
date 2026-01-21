package com.example.worldmap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Username must be alphanumeric with underscores")
    private String username;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @Pattern(regexp = "^[A-Z]{2}$", message = "homeCountry must be ISO-3166-1 alpha-2")
    private String homeCountry;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "themeColor must be hex like #00E5FF")
    private String themeColor;
}