package com.foodbridge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * An NGO, orphanage or shelter that can receive surplus food.
 * Capacity is described by the number of residents and the meals each resident needs per day.
 */
@Entity
@Table(name = "ngos")
public class Ngo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String address;

    @NotNull
    @Column(nullable = false)
    private Double latitude;

    @NotNull
    @Column(nullable = false)
    private Double longitude;

    @Email
    private String contactEmail;

    private String contactPhone;

    @NotNull
    @Min(1)
    @Column(name = "total_residents", nullable = false)
    private Integer totalResidents;

    @NotNull
    @Min(1)
    @Column(name = "meals_per_day", nullable = false)
    private Integer mealsPerDay;

    public Ngo() {
    }

    public Ngo(String name, String address, Double latitude, Double longitude,
               String contactEmail, String contactPhone,
               Integer totalResidents, Integer mealsPerDay) {
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.totalResidents = totalResidents;
        this.mealsPerDay = mealsPerDay;
    }

    /**
     * Total meals this NGO needs to feed all its residents for one day.
     */
    public long getDailyMealRequirement() {
        if (totalResidents == null || mealsPerDay == null) {
            return 0L;
        }
        return (long) totalResidents * mealsPerDay;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Integer getTotalResidents() {
        return totalResidents;
    }

    public void setTotalResidents(Integer totalResidents) {
        this.totalResidents = totalResidents;
    }

    public Integer getMealsPerDay() {
        return mealsPerDay;
    }

    public void setMealsPerDay(Integer mealsPerDay) {
        this.mealsPerDay = mealsPerDay;
    }
}
