package com.foodbridge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Records how many meals from a food post are allocated to one NGO.
 * A post that is split between several NGOs has one allocation row per NGO.
 */
@Entity
@Table(name = "food_post_allocations")
public class FoodPostAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_post_id", nullable = false)
    private FoodPost foodPost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ngo_id", nullable = false)
    private Ngo ngo;

    @Column(name = "allocated_meals", nullable = false)
    private Integer allocatedMeals;

    /** Distance in km between the pickup point and the NGO, if coordinates were given. */
    @Column(name = "distance_km")
    private Double distanceKm;

    @Column(name = "allocated_at", nullable = false)
    private Instant allocatedAt = Instant.now();

    public FoodPostAllocation() {
    }

    public FoodPostAllocation(FoodPost foodPost, Ngo ngo, Integer allocatedMeals, Double distanceKm) {
        this.foodPost = foodPost;
        this.ngo = ngo;
        this.allocatedMeals = allocatedMeals;
        this.distanceKm = distanceKm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FoodPost getFoodPost() {
        return foodPost;
    }

    public void setFoodPost(FoodPost foodPost) {
        this.foodPost = foodPost;
    }

    public Ngo getNgo() {
        return ngo;
    }

    public void setNgo(Ngo ngo) {
        this.ngo = ngo;
    }

    public Integer getAllocatedMeals() {
        return allocatedMeals;
    }

    public void setAllocatedMeals(Integer allocatedMeals) {
        this.allocatedMeals = allocatedMeals;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Instant getAllocatedAt() {
        return allocatedAt;
    }

    public void setAllocatedAt(Instant allocatedAt) {
        this.allocatedAt = allocatedAt;
    }
}
