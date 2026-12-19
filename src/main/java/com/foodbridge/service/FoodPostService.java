package com.foodbridge.service;

import com.foodbridge.dto.FoodPostRequest;
import com.foodbridge.dto.FoodPostResponse;
import com.foodbridge.exception.ResourceNotFoundException;
import com.foodbridge.model.FoodPost;
import com.foodbridge.model.FoodPostAllocation;
import com.foodbridge.model.PostStatus;
import com.foodbridge.repository.FoodPostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodPostService {

    private final FoodPostRepository foodPostRepository;
    private final MealMatchingService matchingService;

    public FoodPostService(FoodPostRepository foodPostRepository, MealMatchingService matchingService) {
        this.foodPostRepository = foodPostRepository;
        this.matchingService = matchingService;
    }

    /**
     * Creates a food post, sets it AVAILABLE, then matches it to nearby NGOs.
     * If the quantity is not enough for the nearest NGO, it is split across several NGOs.
     */
    @Transactional
    public FoodPostResponse create(FoodPostRequest request) {
        if (!request.pickupWindowEnd().isAfter(request.pickupWindowStart())) {
            throw new IllegalArgumentException("pickupWindowEnd must be after pickupWindowStart");
        }

        FoodPost post = new FoodPost();
        post.setDonorId(request.donorId());
        post.setFoodDescription(request.foodDescription());
        post.setQuantity(request.quantity());
        post.setPickupAddress(request.pickupAddress());
        post.setPickupLatitude(request.pickupLatitude());
        post.setPickupLongitude(request.pickupLongitude());
        post.setPickupWindowStart(request.pickupWindowStart());
        post.setPickupWindowEnd(request.pickupWindowEnd());
        post.setStatus(PostStatus.AVAILABLE);

        FoodPost saved = foodPostRepository.save(post);

        MealMatchingService.MatchResult matchResult = matchingService.match(saved);
        for (FoodPostAllocation allocation : matchResult.allocations()) {
            allocation.setFoodPost(saved);
            saved.getAllocations().add(allocation);
        }
        FoodPost persisted = foodPostRepository.save(saved);

        boolean split = matchResult.allocations().size() > 1;
        return FoodPostResponse.from(persisted, matchResult.sufficientForMatchedNgo(), split);
    }

    @Transactional(readOnly = true)
    public FoodPostResponse getById(Long id) {
        FoodPost post = foodPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food post not found with id " + id));
        boolean split = post.getAllocations().size() > 1;
        boolean sufficient = split || post.getAllocations().isEmpty()
                ? !split
                : true;
        return FoodPostResponse.from(post, sufficient, split);
    }

    @Transactional(readOnly = true)
    public List<FoodPostResponse> listAll() {
        return foodPostRepository.findAll().stream()
                .map(post -> {
                    boolean split = post.getAllocations().size() > 1;
                    return FoodPostResponse.from(post, !split, split);
                })
                .toList();
    }
}
