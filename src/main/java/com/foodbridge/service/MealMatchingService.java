package com.foodbridge.service;

import com.foodbridge.model.FoodPost;
import com.foodbridge.model.FoodPostAllocation;
import com.foodbridge.model.Ngo;
import com.foodbridge.repository.NgoRepository;
import com.foodbridge.util.HaversineUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Matches a food post to nearby NGOs based on their meal capacity.
 *
 * Rules:
 * 1. NGOs are ordered by Haversine distance from the pickup point (nearest first).
 * 2. If the quantity is enough for the nearest NGO's daily meal requirement
 *    (totalResidents * mealsPerDay), the whole quantity goes to that NGO.
 * 3. If the quantity is not enough for the nearest NGO, the quantity is split
 *    across nearby NGOs (within the configured radius), proportional to each
 *    NGO's daily meal requirement. Integer meal counts are kept exact with the
 *    largest remainder method.
 */
@Service
public class MealMatchingService {

    private final NgoRepository ngoRepository;
    private final double maxRadiusKm;

    public MealMatchingService(NgoRepository ngoRepository,
                               @Value("${foodbridge.matching.max-radius-km:25}") double maxRadiusKm) {
        this.ngoRepository = ngoRepository;
        this.maxRadiusKm = maxRadiusKm;
    }

    public MatchResult match(FoodPost post) {
        List<NgoDistance> ngos = findNgosOrderedByDistance(post);
        if (ngos.isEmpty()) {
            return new MatchResult(false, false, List.of());
        }

        NgoDistance nearest = ngos.get(0);
        int quantity = post.getQuantity();
        long nearestRequirement = nearest.ngo().getDailyMealRequirement();

        if (quantity >= nearestRequirement) {
            FoodPostAllocation allocation =
                    new FoodPostAllocation(post, nearest.ngo(), quantity, nearest.distanceKm());
            return new MatchResult(true, true, List.of(allocation));
        }

        // Quantity is not sufficient for the nearest NGO: split it across nearby NGOs.
        List<NgoDistance> nearby = ngos.stream()
                .filter(n -> n.distanceKm() == null || n.distanceKm() <= maxRadiusKm)
                .toList();
        if (nearby.isEmpty()) {
            nearby = List.of(nearest);
        }

        int[] shares = splitProportionally(quantity, nearby);
        List<FoodPostAllocation> allocations = new ArrayList<>();
        for (int i = 0; i < nearby.size(); i++) {
            if (shares[i] > 0) {
                NgoDistance candidate = nearby.get(i);
                allocations.add(new FoodPostAllocation(
                        post, candidate.ngo(), shares[i], candidate.distanceKm()));
            }
        }
        return new MatchResult(!allocations.isEmpty(), false, allocations);
    }

    private List<NgoDistance> findNgosOrderedByDistance(FoodPost post) {
        List<Ngo> allNgos = ngoRepository.findAll();
        boolean hasCoordinates = post.getPickupLatitude() != null && post.getPickupLongitude() != null;

        List<NgoDistance> result = new ArrayList<>();
        for (Ngo ngo : allNgos) {
            Double distance = hasCoordinates
                    ? HaversineUtil.calculateDistanceKm(
                            post.getPickupLatitude(), post.getPickupLongitude(),
                            ngo.getLatitude(), ngo.getLongitude())
                    : null;
            result.add(new NgoDistance(ngo, distance));
        }
        result.sort(Comparator
                .comparing(NgoDistance::distanceKm, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(nd -> nd.ngo().getId(), Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    /**
     * Splits the quantity across candidates in proportion to their daily meal requirement.
     * Uses the largest remainder method so the shares are whole meals and sum to the quantity.
     */
    static int[] splitProportionally(int quantity, List<NgoDistance> candidates) {
        int count = candidates.size();
        int[] shares = new int[count];
        if (count == 0 || quantity <= 0) {
            return shares;
        }

        long totalRequirement = candidates.stream()
                .mapToLong(c -> Math.max(1L, c.ngo().getDailyMealRequirement()))
                .sum();

        long[] remainders = new long[count];
        int allocated = 0;
        for (int i = 0; i < count; i++) {
            long requirement = Math.max(1L, candidates.get(i).ngo().getDailyMealRequirement());
            long numerator = quantity * requirement;
            shares[i] = (int) (numerator / totalRequirement);
            remainders[i] = numerator % totalRequirement;
            allocated += shares[i];
        }

        int leftover = quantity - allocated;
        while (leftover > 0) {
            int best = -1;
            for (int i = 0; i < count; i++) {
                if (best == -1 || remainders[i] > remainders[best]) {
                    best = i;
                }
            }
            shares[best]++;
            remainders[best] = -1; // give at most one extra meal per candidate per round
            leftover--;
            if (leftover > 0 && allRemaindersUsed(remainders)) {
                for (int i = 0; i < count; i++) {
                    shares[i]++;
                    leftover--;
                    if (leftover == 0) {
                        break;
                    }
                }
            }
        }
        return shares;
    }

    private static boolean allRemaindersUsed(long[] remainders) {
        for (long remainder : remainders) {
            if (remainder >= 0) {
                return false;
            }
        }
        return true;
    }

    public record NgoDistance(Ngo ngo, Double distanceKm) {
    }

    public record MatchResult(boolean matched, boolean sufficientForMatchedNgo,
                              List<FoodPostAllocation> allocations) {
    }
}
