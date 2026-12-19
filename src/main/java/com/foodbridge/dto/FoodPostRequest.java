package com.foodbridge.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record FoodPostRequest(
        @NotNull Long donorId,
        @NotBlank String foodDescription,
        /** Quantity in meals (number of people the food can feed). */
        @NotNull @Min(1) Integer quantity,
        @NotBlank String pickupAddress,
        /** Pickup latitude, used for nearest NGO matching. */
        Double pickupLatitude,
        /** Pickup longitude, used for nearest NGO matching. */
        Double pickupLongitude,
        @NotNull LocalDateTime pickupWindowStart,
        @NotNull LocalDateTime pickupWindowEnd
) {
}
