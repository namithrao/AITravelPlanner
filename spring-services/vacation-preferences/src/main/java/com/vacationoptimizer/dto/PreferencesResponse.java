package com.vacationoptimizer.dto;

import com.vacationoptimizer.model.UserPreferences;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Response DTO for user vacation preferences.
 * Includes computed fields and metadata for client consumption.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferencesResponse {
    
    private String userId;
    
    // Budget constraints
    private BigDecimal maxBudget;
    private BigDecimal idealBudget;
    private BigDecimal minBudget;
    
    // Computed budget fields
    private BigDecimal budgetFlexibility; // percentage flexibility
    private BigDecimal effectiveBudget; // the budget to use for optimization
    
    // Duration preferences
    private Integer maxDays;
    private Integer idealDays;
    private Integer minDays;
    private Integer effectiveDuration; // the duration to use for optimization
    
    // Travel style preference
    private String travelStyle;
    
    // Activity preferences
    @Builder.Default
    private List<String> preferredActivities = new ArrayList<>();
    
    @Builder.Default
    private List<String> avoidedActivities = new ArrayList<>();
    
    // Special requirements
    private Boolean accessibilityRequired;
    
    @Builder.Default
    private List<String> dietaryRestrictions = new ArrayList<>();
    
    // Environmental preferences
    private String climatePreference;
    
    @Builder.Default
    private List<String> languagePreferences = new ArrayList<>();
    
    // Optimization weights
    private BigDecimal budgetImportance;
    private BigDecimal activityImportance;
    private BigDecimal weatherImportance;
    private BigDecimal convenienceImportance;
    
    // User profile information
    private String homeLocation;
    
    @Builder.Default
    private List<String> passportCountries = new ArrayList<>();
    
    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long version;
    
    // Computed recommendation fields
    private String recommendedTravelStyle; // suggestion based on preferences
    private List<String> suggestedDestinationTypes; // beach, mountain, city, etc.
    private String budgetCategory; // budget, mid-range, luxury
    
    /**
     * Convert entity to response DTO with computed fields.
     */
    public static PreferencesResponse fromEntity(UserPreferences preferences) {
        if (preferences == null) {
            return createDefaultResponse("unknown");
        }
        
        PreferencesResponseBuilder builder = PreferencesResponse.builder()
                .userId(preferences.getUserId())
                .maxBudget(preferences.getMaxBudget())
                .idealBudget(preferences.getIdealBudget())
                .minBudget(preferences.getMinBudget())
                .maxDays(preferences.getMaxDays())
                .idealDays(preferences.getIdealDays())
                .minDays(preferences.getMinDays())
                .travelStyle(preferences.getTravelStyle())
                .preferredActivities(preferences.getPreferredActivities() != null ? 
                                   new ArrayList<>(preferences.getPreferredActivities()) : new ArrayList<>())
                .avoidedActivities(preferences.getAvoidedActivities() != null ? 
                                 new ArrayList<>(preferences.getAvoidedActivities()) : new ArrayList<>())
                .accessibilityRequired(preferences.getAccessibilityRequired())
                .dietaryRestrictions(preferences.getDietaryRestrictions() != null ? 
                                   new ArrayList<>(preferences.getDietaryRestrictions()) : new ArrayList<>())
                .climatePreference(preferences.getClimatePreference())
                .languagePreferences(preferences.getLanguagePreferences() != null ? 
                                    new ArrayList<>(preferences.getLanguagePreferences()) : new ArrayList<>())
                .budgetImportance(preferences.getBudgetImportance())
                .activityImportance(preferences.getActivityImportance())
                .weatherImportance(preferences.getWeatherImportance())
                .convenienceImportance(preferences.getConvenienceImportance())
                .homeLocation(preferences.getHomeLocation())
                .passportCountries(preferences.getPassportCountries() != null ? 
                                 new ArrayList<>(preferences.getPassportCountries()) : new ArrayList<>())
                .createdAt(preferences.getCreatedAt())
                .updatedAt(preferences.getUpdatedAt())
                .version(preferences.getVersion());
        
        // Add computed fields
        builder.budgetFlexibility(preferences.calculateBudgetFlexibility())
               .effectiveBudget(preferences.getEffectiveBudget())
               .effectiveDuration(preferences.getEffectiveDuration())
               .recommendedTravelStyle(calculateRecommendedTravelStyle(preferences))
               .suggestedDestinationTypes(calculateSuggestedDestinationTypes(preferences))
               .budgetCategory(calculateBudgetCategory(preferences.getEffectiveBudget()));
        
        return builder.build();
    }
    
    /**
     * Create default response for new users.
     */
    public static PreferencesResponse createDefaultResponse(String userId) {
        return PreferencesResponse.builder()
                .userId(userId)
                .maxBudget(BigDecimal.valueOf(3000))
                .idealBudget(BigDecimal.valueOf(1500))
                .minBudget(BigDecimal.valueOf(500))
                .maxDays(10)
                .idealDays(7)
                .minDays(3)
                .travelStyle("comfort")
                .preferredActivities(List.of("beach", "culture", "food", "sightseeing"))
                .avoidedActivities(List.of("extreme sports"))
                .accessibilityRequired(false)
                .dietaryRestrictions(new ArrayList<>())
                .climatePreference("temperate")
                .languagePreferences(List.of("English"))
                .budgetImportance(BigDecimal.valueOf(0.7))
                .activityImportance(BigDecimal.valueOf(0.8))
                .weatherImportance(BigDecimal.valueOf(0.6))
                .convenienceImportance(BigDecimal.valueOf(0.5))
                .passportCountries(new ArrayList<>())
                .budgetFlexibility(BigDecimal.valueOf(0.67))
                .effectiveBudget(BigDecimal.valueOf(1500))
                .effectiveDuration(7)
                .recommendedTravelStyle("comfort")
                .suggestedDestinationTypes(List.of("beach", "cultural cities", "scenic destinations"))
                .budgetCategory("mid-range")
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    private static String calculateRecommendedTravelStyle(UserPreferences preferences) {
        BigDecimal budget = preferences.getEffectiveBudget();
        if (budget == null) return "comfort";
        
        if (budget.compareTo(BigDecimal.valueOf(1000)) <= 0) return "budget";
        if (budget.compareTo(BigDecimal.valueOf(5000)) >= 0) return "luxury";
        
        // Check if user prefers adventure activities
        List<String> activities = preferences.getPreferredActivities();
        if (activities != null && (activities.contains("adventure") || 
                                  activities.contains("hiking") || 
                                  activities.contains("extreme sports"))) {
            return "adventure";
        }
        
        return "comfort";
    }
    
    private static List<String> calculateSuggestedDestinationTypes(UserPreferences preferences) {
        List<String> suggestions = new ArrayList<>();
        List<String> activities = preferences.getPreferredActivities();
        
        if (activities == null || activities.isEmpty()) {
            return List.of("beach", "cultural cities", "scenic destinations");
        }
        
        if (activities.contains("beach") || activities.contains("swimming")) {
            suggestions.add("beach destinations");
        }
        if (activities.contains("culture") || activities.contains("museums")) {
            suggestions.add("cultural cities");
        }
        if (activities.contains("hiking") || activities.contains("nature")) {
            suggestions.add("mountain destinations");
        }
        if (activities.contains("food") || activities.contains("cuisine")) {
            suggestions.add("culinary hotspots");
        }
        if (activities.contains("adventure") || activities.contains("extreme sports")) {
            suggestions.add("adventure destinations");
        }
        if (activities.contains("shopping")) {
            suggestions.add("shopping cities");
        }
        if (activities.contains("nightlife")) {
            suggestions.add("vibrant nightlife cities");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("scenic destinations");
        }
        
        return suggestions;
    }
    
    private static String calculateBudgetCategory(BigDecimal budget) {
        if (budget == null) return "mid-range";
        
        if (budget.compareTo(BigDecimal.valueOf(1000)) <= 0) return "budget";
        if (budget.compareTo(BigDecimal.valueOf(3000)) <= 0) return "mid-range";
        return "luxury";
    }
}