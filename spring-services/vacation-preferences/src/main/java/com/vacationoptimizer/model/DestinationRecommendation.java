package com.vacationoptimizer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents an AI-powered destination recommendation with scoring and reasoning.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DestinationRecommendation {
    
    // Basic destination information
    private String name;
    private String country;
    private String region;
    private String continent;
    
    // Matching and scoring
    private BigDecimal matchScore; // 0-100 overall match score
    private BigDecimal estimatedCost;
    private Integer duration; // recommended duration in days
    
    // Why this destination matches user preferences
    @Builder.Default
    private List<String> reasons = new ArrayList<>();
    
    // Available activities that match user preferences
    @Builder.Default
    private List<String> activities = new ArrayList<>();
    
    // Climate and timing information
    private String climate;
    private String bestTime;
    private String currentSeason;
    private String weatherDescription;
    
    // Practical information
    private String tip;
    private Boolean visaRequired;
    private String currency;
    private String timeZone;
    private Integer flightDuration; // estimated flight time in hours
    
    // Detailed scoring breakdown
    private BigDecimal budgetMatch; // how well it fits the budget (0-100)
    private BigDecimal activityMatch; // activity preference match (0-100)
    private BigDecimal climateMatch; // climate preference match (0-100)
    private BigDecimal convenienceMatch; // convenience factors (0-100)
    
    // Cost breakdown
    private BigDecimal accommodationCost;
    private BigDecimal transportationCost;
    private BigDecimal activityCost;
    private BigDecimal foodCost;
    
    // Special features
    @Builder.Default
    private List<String> highlights = new ArrayList<>(); // unique selling points
    
    @Builder.Default
    private List<String> warnings = new ArrayList<>(); // potential issues
    
    // Accessibility and dietary information
    private Boolean accessibilityFriendly;
    @Builder.Default
    private List<String> availableCuisines = new ArrayList<>();
    @Builder.Default
    private List<String> dietaryAccommodations = new ArrayList<>();
    
    // Language information
    @Builder.Default
    private List<String> spokenLanguages = new ArrayList<>();
    private Boolean englishWidelySpoken;
    
    // Seasonal considerations
    private String peakSeason;
    private String shoulderSeason;
    private String offSeason;
    private String crowdLevel; // LOW, MEDIUM, HIGH
    
    // Recommendation metadata
    private String recommendationEngine; // AI_ALGORITHM, COLLABORATIVE_FILTERING, etc.
    private String confidence; // HIGH, MEDIUM, LOW
    private Long generatedTimestamp;
    
    // Helper methods
    public void addReason(String reason) {
        this.reasons.add(reason);
    }
    
    public void addActivity(String activity) {
        this.activities.add(activity);
    }
    
    public void addHighlight(String highlight) {
        this.highlights.add(highlight);
    }
    
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
    
    public BigDecimal getDailyCost() {
        if (duration == null || duration == 0 || estimatedCost == null) {
            return BigDecimal.ZERO;
        }
        return estimatedCost.divide(BigDecimal.valueOf(duration), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public boolean isHighMatch() {
        return matchScore != null && matchScore.compareTo(BigDecimal.valueOf(80)) >= 0;
    }
    
    public boolean isBudgetFriendly(BigDecimal maxBudget) {
        return estimatedCost != null && maxBudget != null && 
               estimatedCost.compareTo(maxBudget) <= 0;
    }
    
    public boolean hasActivity(String activity) {
        return activities.stream()
                .anyMatch(a -> a.toLowerCase().contains(activity.toLowerCase()));
    }
    
    public String getRecommendationRank() {
        if (matchScore == null) return "Unranked";
        
        BigDecimal score = matchScore;
        if (score.compareTo(BigDecimal.valueOf(90)) >= 0) return "Excellent Match";
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) return "Great Match";
        if (score.compareTo(BigDecimal.valueOf(70)) >= 0) return "Good Match";
        if (score.compareTo(BigDecimal.valueOf(60)) >= 0) return "Fair Match";
        return "Poor Match";
    }
}