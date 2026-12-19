package com.foodbridge;

import com.foodbridge.dto.FoodPostRequest;
import com.foodbridge.dto.FoodPostResponse;
import com.foodbridge.dto.MealTrackingResponse;
import com.foodbridge.dto.NgoRequest;
import com.foodbridge.dto.NgoResponse;
import com.foodbridge.repository.FoodPostAllocationRepository;
import com.foodbridge.repository.FoodPostRepository;
import com.foodbridge.repository.NgoRepository;
import com.foodbridge.service.FoodPostService;
import com.foodbridge.service.NgoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class FoodBridgeApplicationTests {

    @Autowired
    private NgoService ngoService;

    @Autowired
    private FoodPostService foodPostService;

    @Autowired
    private NgoRepository ngoRepository;

    @Autowired
    private FoodPostRepository foodPostRepository;

    @Autowired
    private FoodPostAllocationRepository allocationRepository;

    @BeforeEach
    void cleanDatabase() {
        allocationRepository.deleteAll();
        foodPostRepository.deleteAll();
        ngoRepository.deleteAll();
    }

    private NgoResponse createNgo(String name, double lat, double lng, int residents, int mealsPerDay) {
        return ngoService.create(new NgoRequest(
                name, "Address of " + name, lat, lng,
                "contact@" + name.toLowerCase() + ".org", "9999999999",
                residents, mealsPerDay));
    }

    private FoodPostRequest postRequest(int quantity) {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        return new FoodPostRequest(1L, "Fresh meals", quantity, "Donor address",
                12.9716, 77.5946, start, start.plusHours(2));
    }

    @Test
    void ngoStoresCapacityAndComputesDailyRequirement() {
        NgoResponse ngo = createNgo("Hope", 12.9716, 77.5946, 50, 3);

        assertEquals(50, ngo.totalResidents());
        assertEquals(3, ngo.mealsPerDay());
        assertEquals(150, ngo.dailyMealRequirement());
    }

    @Test
    void sufficientQuantityGoesToNearestNgo() {
        createNgo("Far", 13.5, 77.5946, 10, 2);
        NgoResponse nearest = createNgo("Near", 12.9717, 77.5946, 10, 2);

        FoodPostResponse response = foodPostService.create(postRequest(20));

        assertTrue(response.matched());
        assertTrue(response.sufficientForMatchedNgo());
        assertFalse(response.splitAcrossNgos());
        assertEquals(1, response.allocations().size());
        assertEquals(nearest.id(), response.allocations().get(0).ngoId());
        assertEquals(20, response.allocations().get(0).allocatedMeals());
    }

    @Test
    void insufficientQuantityIsSplitAcrossNearbyNgos() {
        NgoResponse near = createNgo("Near", 12.9716, 77.5946, 40, 5); // needs 200
        NgoResponse mid = createNgo("Mid", 12.98, 77.5946, 20, 5);   // needs 100
        createNgo("FarAway", 14.0, 77.5946, 100, 5);                  // outside radius

        FoodPostResponse response = foodPostService.create(postRequest(90));

        assertTrue(response.matched());
        assertFalse(response.sufficientForMatchedNgo());
        assertTrue(response.splitAcrossNgos());
        assertEquals(2, response.allocations().size());
        int total = response.allocations().stream().mapToInt(a -> a.allocatedMeals()).sum();
        assertEquals(90, total);
        assertEquals(near.id(), response.allocations().get(0).ngoId());
        assertEquals(60, response.allocations().get(0).allocatedMeals());
        assertEquals(mid.id(), response.allocations().get(1).ngoId());
        assertEquals(30, response.allocations().get(1).allocatedMeals());
    }

    @Test
    void splitKeepsWholeMealsWhenDivisionIsNotExact() {
        NgoResponse a = createNgo("A", 12.9716, 77.5946, 10, 2); // 20
        NgoResponse b = createNgo("B", 12.9720, 77.5946, 10, 2); // 20
        NgoResponse c = createNgo("C", 12.9730, 77.5946, 10, 2); // 20

        FoodPostResponse response = foodPostService.create(postRequest(10));

        assertEquals(3, response.allocations().size());
        int total = response.allocations().stream().mapToInt(x -> x.allocatedMeals()).sum();
        assertEquals(10, total);
        assertEquals(a.id(), response.allocations().get(0).ngoId());
        assertEquals(4, response.allocations().get(0).allocatedMeals());
        assertEquals(b.id(), response.allocations().get(1).ngoId());
        assertEquals(3, response.allocations().get(1).allocatedMeals());
        assertEquals(c.id(), response.allocations().get(2).ngoId());
        assertEquals(3, response.allocations().get(2).allocatedMeals());
    }

    @Test
    void noNgosLeavesPostUnmatchedAndAvailable() {
        FoodPostResponse response = foodPostService.create(postRequest(30));

        assertFalse(response.matched());
        assertEquals("AVAILABLE", response.status());
        assertEquals(0, response.allocations().size());
    }

    @Test
    void mealTrackingSumsAllocatedMeals() {
        NgoResponse ngo = createNgo("Track", 12.9716, 77.5946, 10, 2); // needs 20
        foodPostService.create(postRequest(50));
        foodPostService.create(postRequest(50));

        MealTrackingResponse tracking = ngoService.getMealTracking(ngo.id());

        assertEquals(20, tracking.dailyMealRequirement());
        assertEquals(100, tracking.totalMealsReceived());
        assertEquals(2, tracking.allocationCount());
    }

    @Test
    void invalidNgoCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> foodPostService.create(new FoodPostRequest(
                        1L, "Food", 10, "Addr", 12.97, 77.59,
                        LocalDateTime.now().plusHours(2),
                        LocalDateTime.now().plusHours(1))));
    }
}
