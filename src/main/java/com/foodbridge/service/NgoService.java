package com.foodbridge.service;

import com.foodbridge.dto.AllocationResponse;
import com.foodbridge.dto.MealTrackingResponse;
import com.foodbridge.dto.NgoRequest;
import com.foodbridge.dto.NgoResponse;
import com.foodbridge.exception.ResourceNotFoundException;
import com.foodbridge.model.FoodPostAllocation;
import com.foodbridge.model.Ngo;
import com.foodbridge.repository.FoodPostAllocationRepository;
import com.foodbridge.repository.NgoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class NgoService {

    private final NgoRepository ngoRepository;
    private final FoodPostAllocationRepository allocationRepository;

    public NgoService(NgoRepository ngoRepository, FoodPostAllocationRepository allocationRepository) {
        this.ngoRepository = ngoRepository;
        this.allocationRepository = allocationRepository;
    }

    @Transactional
    public NgoResponse create(NgoRequest request) {
        Ngo ngo = new Ngo();
        applyRequest(ngo, request);
        return NgoResponse.from(ngoRepository.save(ngo));
    }

    @Transactional(readOnly = true)
    public List<NgoResponse> listAll() {
        return ngoRepository.findAll().stream()
                .map(NgoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NgoResponse getById(Long id) {
        return NgoResponse.from(findNgo(id));
    }

    @Transactional
    public NgoResponse update(Long id, NgoRequest request) {
        Ngo ngo = findNgo(id);
        applyRequest(ngo, request);
        return NgoResponse.from(ngoRepository.save(ngo));
    }

    @Transactional(readOnly = true)
    public MealTrackingResponse getMealTracking(Long id) {
        Ngo ngo = findNgo(id);
        List<FoodPostAllocation> allocations =
                allocationRepository.findByNgoIdOrderByAllocatedAtDesc(id);
        long totalMealsReceived = allocationRepository.sumAllocatedMealsByNgoId(id);
        long requirement = ngo.getDailyMealRequirement();

        LocalDate today = LocalDate.now();
        long mealsReceivedToday = allocations.stream()
                .filter(a -> LocalDate.ofInstant(a.getAllocatedAt(), ZoneId.systemDefault()).equals(today))
                .mapToLong(FoodPostAllocation::getAllocatedMeals)
                .sum();

        return new MealTrackingResponse(
                ngo.getId(),
                ngo.getName(),
                ngo.getTotalResidents(),
                ngo.getMealsPerDay(),
                requirement,
                totalMealsReceived,
                Math.max(0L, requirement - mealsReceivedToday),
                allocations.size(),
                allocations.stream().map(AllocationResponse::from).toList()
        );
    }

    private Ngo findNgo(Long id) {
        return ngoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id " + id));
    }

    private void applyRequest(Ngo ngo, NgoRequest request) {
        ngo.setName(request.name());
        ngo.setAddress(request.address());
        ngo.setLatitude(request.latitude());
        ngo.setLongitude(request.longitude());
        ngo.setContactEmail(request.contactEmail());
        ngo.setContactPhone(request.contactPhone());
        ngo.setTotalResidents(request.totalResidents());
        ngo.setMealsPerDay(request.mealsPerDay());
    }
}
