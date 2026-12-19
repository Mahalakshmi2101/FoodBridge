package com.foodbridge.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NgoRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @Email String contactEmail,
        String contactPhone,
        @NotNull @Min(1) Integer totalResidents,
        @NotNull @Min(1) Integer mealsPerDay
) {
}
