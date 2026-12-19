package com.foodbridge.dto;

import com.foodbridge.model.FoodPostAllocation;

public record AllocationResponse(
        Long allocationId,
        Long ngoId,
        String ngoName,
        Integer allocatedMeals,
        Double distanceKm
) {
    public static AllocationResponse from(FoodPostAllocation allocation) {
        return new AllocationResponse(
                allocation.getId(),
                allocation.getNgo().getId(),
                allocation.getNgo().getName(),
                allocation.getAllocatedMeals(),
                allocation.getDistanceKm()
        );
    }
}
