package com.vacationoptimizer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents a vacation plan for validation and optimization.
 * This is a transient object used for API requests/responses and optimization calculations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VacationPlan {
    
    private String destination;
    private String country;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer duration; // in days
    
    // Budget breakdown
    private BigDecimal totalBudget;
    private BigDecimal accommodationCost;
    private BigDecimal transportationCost;
    private BigDecimal activityCost;
    private BigDecimal foodCost;
    private BigDecimal miscellaneousCost;
    
    // Activities and experiences
    @Builder.Default
    private List<String> plannedActivities = new ArrayList<>();
    
    @Builder.Default
    private List<String> accommodationTypes = new ArrayList<>(); // hotel, airbnb, hostel, etc.
    
    // Transportation details
    @Builder.Default
    private List<String> transportationModes = new ArrayList<>(); // flight, train, car, etc.
    
    // Weather and seasonal information
    private String expectedWeather;
    private String season;
    private Integer averageTemperature;
    
    // Special considerations
    private Boolean accessibilityFriendly;
    @Builder.Default
    private List<String> availableCuisines = new ArrayList<>();
    @Builder.Default
    private List<String> spokenLanguages = new ArrayList<>();
    
    // Convenience factors
    private Integer flightDuration; // in minutes
    private Integer timezoneDifference; // in hours
    private Boolean visaRequired;
    
    // User-provided information
    private String description;
    private String source; // manual, recommendation_engine, travel_agent, etc.
    
    // Calculated metrics (populated during optimization)
    private BigDecimal budgetEfficiency; // value per dollar spent
    private BigDecimal activityMatch; // percentage match with user preferences
    private BigDecimal weatherSuitability; // weather match score
    private BigDecimal convenienceScore; // overall convenience rating
    private BigDecimal overallScore; // weighted overall optimization score
    
    // Helper methods for calculations
    public BigDecimal calculateTotalCost() {
        BigDecimal total = BigDecimal.ZERO;
        if (accommodationCost != null) total = total.add(accommodationCost);
        if (transportationCost != null) total = total.add(transportationCost);
        if (activityCost != null) total = total.add(activityCost);
        if (foodCost != null) total = total.add(foodCost);
        if (miscellaneousCost != null) total = total.add(miscellaneousCost);
        return total;
    }
    
    public BigDecimal getDailyCost() {
        if (duration == null || duration == 0) return BigDecimal.ZERO;
        return calculateTotalCost().divide(BigDecimal.valueOf(duration), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public boolean hasActivity(String activity) {
        return plannedActivities.stream()
                .anyMatch(a -> a.toLowerCase().contains(activity.toLowerCase()));
    }
    
    public boolean supportsAccessibility() {
        return Boolean.TRUE.equals(accessibilityFriendly);
    }
    
    public boolean hasCuisine(String cuisine) {
        return availableCuisines.stream()
                .anyMatch(c -> c.toLowerCase().contains(cuisine.toLowerCase()));
    }
    
    public boolean hasLanguage(String language) {
        return spokenLanguages.stream()
                .anyMatch(l -> l.toLowerCase().contains(language.toLowerCase()));
    }
    
    public Integer getActualDuration() {
        if (duration != null) return duration;
        if (startDate != null && endDate != null) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
        return null;
    }
}