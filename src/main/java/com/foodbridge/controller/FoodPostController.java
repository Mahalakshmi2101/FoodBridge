package com.foodbridge.controller;

import com.foodbridge.dto.AllocationResponse;
import com.foodbridge.dto.FoodPostRequest;
import com.foodbridge.dto.FoodPostResponse;
import com.foodbridge.service.FoodPostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/food-posts")
public class FoodPostController {

    private final FoodPostService foodPostService;

    public FoodPostController(FoodPostService foodPostService) {
        this.foodPostService = foodPostService;
    }

    @PostMapping
    public ResponseEntity<FoodPostResponse> create(@Valid @RequestBody FoodPostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(foodPostService.create(request));
    }

    @GetMapping
    public List<FoodPostResponse> listAll() {
        return foodPostService.listAll();
    }

    @GetMapping("/{id}")
    public FoodPostResponse getById(@PathVariable Long id) {
        return foodPostService.getById(id);
    }

    @GetMapping("/{id}/allocations")
    public List<AllocationResponse> getAllocations(@PathVariable Long id) {
        return foodPostService.getById(id).allocations();
    }
}
