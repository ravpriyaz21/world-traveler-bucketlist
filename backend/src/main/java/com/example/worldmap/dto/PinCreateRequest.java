package com.example.worldmap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PinCreateRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$", message = "countryCode must be ISO-3166-1 alpha-2")
    private String countryCode;

    @NotBlank
    @Pattern(regexp = "^(WANT|VISITED)$", message = "status must be WANT or VISITED")
    private String status;

    @NotBlank
    @Pattern(regexp = "^(HIGH|MEDIUM|LOW)$", message = "priority must be HIGH/MEDIUM/LOW")
    private String priority;

    @Size(max = 500)
    private String notes;
}