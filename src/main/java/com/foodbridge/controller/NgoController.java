package com.foodbridge.controller;

import com.foodbridge.dto.MealTrackingResponse;
import com.foodbridge.dto.NgoRequest;
import com.foodbridge.dto.NgoResponse;
import com.foodbridge.service.NgoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ngos")
public class NgoController {

    private final NgoService ngoService;

    public NgoController(NgoService ngoService) {
        this.ngoService = ngoService;
    }

    @PostMapping
    public ResponseEntity<NgoResponse> create(@Valid @RequestBody NgoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ngoService.create(request));
    }

    @GetMapping
    public List<NgoResponse> listAll() {
        return ngoService.listAll();
    }

    @GetMapping("/{id}")
    public NgoResponse getById(@PathVariable Long id) {
        return ngoService.getById(id);
    }

    @PutMapping("/{id}")
    public NgoResponse update(@PathVariable Long id, @Valid @RequestBody NgoRequest request) {
        return ngoService.update(id, request);
    }

    @GetMapping("/{id}/meal-tracking")
    public MealTrackingResponse getMealTracking(@PathVariable Long id) {
        return ngoService.getMealTracking(id);
    }
}
