package com.foodbridge.dto;

import com.foodbridge.model.Ngo;

public record NgoResponse(
        Long id,
        String name,
        String address,
        Double latitude,
        Double longitude,
        String contactEmail,
        String contactPhone,
        Integer totalResidents,
        Integer mealsPerDay,
        long dailyMealRequirement
) {
    public static NgoResponse from(Ngo ngo) {
        return new NgoResponse(
                ngo.getId(),
                ngo.getName(),
                ngo.getAddress(),
                ngo.getLatitude(),
                ngo.getLongitude(),
                ngo.getContactEmail(),
                ngo.getContactPhone(),
                ngo.getTotalResidents(),
                ngo.getMealsPerDay(),
                ngo.getDailyMealRequirement()
        );
    }
}
