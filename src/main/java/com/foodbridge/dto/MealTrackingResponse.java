package com.foodbridge.dto;

import java.util.List;

/**
 * Meal tracking summary for one NGO: its daily capacity and the meals it has received so far.
 */
public record MealTrackingResponse(
        Long ngoId,
        String ngoName,
        Integer totalResidents,
        Integer mealsPerDay,
        long dailyMealRequirement,
        long totalMealsReceived,
        long remainingDailyNeedToday,
        int allocationCount,
        List<AllocationResponse> recentAllocations
) {
}
