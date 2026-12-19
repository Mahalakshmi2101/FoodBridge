package com.foodbridge.repository;

import com.foodbridge.model.FoodPostAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoodPostAllocationRepository extends JpaRepository<FoodPostAllocation, Long> {

    List<FoodPostAllocation> findByFoodPostIdOrderByIdAsc(Long foodPostId);

    List<FoodPostAllocation> findByNgoIdOrderByAllocatedAtDesc(Long ngoId);

    @Query("SELECT COALESCE(SUM(a.allocatedMeals), 0) FROM FoodPostAllocation a WHERE a.ngo.id = :ngoId")
    long sumAllocatedMealsByNgoId(@Param("ngoId") Long ngoId);
}
