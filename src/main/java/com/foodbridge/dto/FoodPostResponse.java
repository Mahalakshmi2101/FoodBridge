package com.foodbridge.dto;

import com.foodbridge.model.FoodPost;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public record FoodPostResponse(
        Long id,
        Long donorId,
        String foodDescription,
        Integer quantity,
        String pickupAddress,
        Double pickupLatitude,
        Double pickupLongitude,
        LocalDateTime pickupWindowStart,
        LocalDateTime pickupWindowEnd,
        String status,
        Instant createdAt,
        boolean matched,
        boolean sufficientForMatchedNgo,
        boolean splitAcrossNgos,
        List<AllocationResponse> allocations
) {
    public static FoodPostResponse from(FoodPost post, boolean sufficientForMatchedNgo, boolean splitAcrossNgos) {
        List<AllocationResponse> allocationResponses = post.getAllocations().stream()
                .map(AllocationResponse::from)
                .toList();
        return new FoodPostResponse(
                post.getId(),
                post.getDonorId(),
                post.getFoodDescription(),
                post.getQuantity(),
                post.getPickupAddress(),
                post.getPickupLatitude(),
                post.getPickupLongitude(),
                post.getPickupWindowStart(),
                post.getPickupWindowEnd(),
                post.getStatus().name(),
                post.getCreatedAt(),
                !allocationResponses.isEmpty(),
                sufficientForMatchedNgo,
                splitAcrossNgos,
                allocationResponses
        );
    }
}
