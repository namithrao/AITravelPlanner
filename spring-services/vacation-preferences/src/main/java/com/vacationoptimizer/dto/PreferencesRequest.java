package com.vacationoptimizer.dto;

import com.vacationoptimizer.model.UserPreferences;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

/**
 * Request DTO for updating user vacation preferences.
 * Contains validation rules and conversion methods.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferencesRequest {
    
    // Budget constraints
    @DecimalMin(value = "100.00", message = "Maximum budget must be at least $100")
    @DecimalMax(value = "50000.00", message = "Maximum budget cannot exceed $50,000")
    private BigDecimal maxBudget;
    
    @DecimalMin(value = "100.00", message = "Ideal budget must be at least $100")
    private BigDecimal idealBudget;
    
    @DecimalMin(value = "50.00", message = "Minimum budget must be at least $50")
    private BigDecimal minBudget;
    
    // Duration preferences
    @Min(value = 1, message = "Maximum days must be at least 1")
    @Max(value = 365, message = "Maximum days cannot exceed 365")
    private Integer maxDays;
    
    @Min(value = 1, message = "Ideal days must be at least 1")
    private Integer idealDays;
    
    @Min(value = 1, message = "Minimum days must be at least 1")
    private Integer minDays;
    
    // Travel style preference
    @Pattern(regexp = "budget|comfort|luxury|adventure", 
             message = "Travel style must be one of: budget, comfort, luxury, adventure")
    private String travelStyle;
    
    // Activity preferences
    @Builder.Default
    private List<@NotBlank String> preferredActivities = new ArrayList<>();
    
    @Builder.Default
    private List<@NotBlank String> avoidedActivities = new ArrayList<>();
    
    // Special requirements
    private Boolean accessibilityRequired;
    
    @Builder.Default
    private List<@NotBlank String> dietaryRestrictions = new ArrayList<>();
    
    // Environmental preferences
    @Pattern(regexp = "tropical|temperate|cold|varied|any", 
             message = "Climate preference must be one of: tropical, temperate, cold, varied, any")
    private String climatePreference;
    
    @Builder.Default
    private List<@NotBlank String> languagePreferences = new ArrayList<>();
    
    // Optimization weights (0.0 to 1.0)
    @DecimalMin(value = "0.00", message = "Budget importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Budget importance must be between 0 and 1")
    private BigDecimal budgetImportance;
    
    @DecimalMin(value = "0.00", message = "Activity importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Activity importance must be between 0 and 1")
    private BigDecimal activityImportance;
    
    @DecimalMin(value = "0.00", message = "Weather importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Weather importance must be between 0 and 1")
    private BigDecimal weatherImportance;
    
    @DecimalMin(value = "0.00", message = "Convenience importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Convenience importance must be between 0 and 1")
    private BigDecimal convenienceImportance;
    
    // User profile information
    @Size(max = 100, message = "Home location cannot exceed 100 characters")
    private String homeLocation;
    
    @Builder.Default
    private List<@Size(min = 2, max = 3, message = "Country code must be 2-3 characters") String> passportCountries = new ArrayList<>();
    
    /**
     * Convert DTO to entity with user ID.
     */
    public UserPreferences toEntity(String userId) {
        return UserPreferences.builder()
                .userId(userId)
                .maxBudget(maxBudget)
                .idealBudget(idealBudget)
                .minBudget(minBudget)
                .maxDays(maxDays)
                .idealDays(idealDays)
                .minDays(minDays)
                .travelStyle(travelStyle)
                .preferredActivities(preferredActivities != null ? new ArrayList<>(preferredActivities) : new ArrayList<>())
                .avoidedActivities(avoidedActivities != null ? new ArrayList<>(avoidedActivities) : new ArrayList<>())
                .accessibilityRequired(accessibilityRequired != null ? accessibilityRequired : false)
                .dietaryRestrictions(dietaryRestrictions != null ? new ArrayList<>(dietaryRestrictions) : new ArrayList<>())
                .climatePreference(climatePreference)
                .languagePreferences(languagePreferences != null ? new ArrayList<>(languagePreferences) : new ArrayList<>())
                .budgetImportance(budgetImportance != null ? budgetImportance : BigDecimal.valueOf(0.7))
                .activityImportance(activityImportance != null ? activityImportance : BigDecimal.valueOf(0.8))
                .weatherImportance(weatherImportance != null ? weatherImportance : BigDecimal.valueOf(0.6))
                .convenienceImportance(convenienceImportance != null ? convenienceImportance : BigDecimal.valueOf(0.5))
                .homeLocation(homeLocation)
                .passportCountries(passportCountries != null ? new ArrayList<>(passportCountries) : new ArrayList<>())
                .build();
    }
    
    /**
     * Validate budget constraints are logical.
     */
    @AssertTrue(message = "Maximum budget must be greater than or equal to ideal budget")
    public boolean isBudgetRangeValid() {
        if (maxBudget == null || idealBudget == null) return true;
        return maxBudget.compareTo(idealBudget) >= 0;
    }
    
    @AssertTrue(message = "Ideal budget must be greater than or equal to minimum budget")
    public boolean isIdealBudgetValid() {
        if (idealBudget == null || minBudget == null) return true;
        return idealBudget.compareTo(minBudget) >= 0;
    }
    
    @AssertTrue(message = "Maximum days must be greater than or equal to ideal days")
    public boolean isDurationRangeValid() {
        if (maxDays == null || idealDays == null) return true;
        return maxDays >= idealDays;
    }
    
    @AssertTrue(message = "Ideal days must be greater than or equal to minimum days")
    public boolean isIdealDaysValid() {
        if (idealDays == null || minDays == null) return true;
        return idealDays >= minDays;
    }
    
    @AssertTrue(message = "Optimization weights must sum to a reasonable range (2.0 to 4.0)")
    public boolean areWeightsReasonable() {
        if (budgetImportance == null || activityImportance == null || 
            weatherImportance == null || convenienceImportance == null) {
            return true; // Skip validation if not all weights provided
        }
        
        BigDecimal sum = budgetImportance.add(activityImportance)
                                       .add(weatherImportance)
                                       .add(convenienceImportance);
        
        return sum.compareTo(BigDecimal.valueOf(2.0)) >= 0 && 
               sum.compareTo(BigDecimal.valueOf(4.0)) <= 0;
    }
}