package com.vacationoptimizer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Personal vacation preferences entity for storing user-specific travel constraints,
 * budget parameters, activity preferences, and optimization weights.
 * 
 * This entity supports multi-criteria decision analysis for vacation optimization
 * and integrates with AI-powered recommendation algorithms.
 */
@Entity
@Table(name = "user_preferences")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserPreferences {

    @Id
    @Column(name = "user_id", nullable = false)
    private String userId; // Firebase user ID
    
    // Budget constraints
    @Column(name = "max_budget", precision = 10, scale = 2)
    @DecimalMin(value = "100.00", message = "Maximum budget must be at least $100")
    @DecimalMax(value = "50000.00", message = "Maximum budget cannot exceed $50,000")
    private BigDecimal maxBudget;
    
    @Column(name = "ideal_budget", precision = 10, scale = 2)
    @DecimalMin(value = "100.00", message = "Ideal budget must be at least $100")
    private BigDecimal idealBudget;
    
    @Column(name = "min_budget", precision = 10, scale = 2)
    @DecimalMin(value = "50.00", message = "Minimum budget must be at least $50")
    private BigDecimal minBudget;
    
    // Duration preferences
    @Column(name = "max_days")
    @Min(value = 1, message = "Maximum days must be at least 1")
    @Max(value = 365, message = "Maximum days cannot exceed 365")
    private Integer maxDays;
    
    @Column(name = "ideal_days")
    @Min(value = 1, message = "Ideal days must be at least 1")
    private Integer idealDays;
    
    @Column(name = "min_days")
    @Min(value = 1, message = "Minimum days must be at least 1")
    private Integer minDays;
    
    // Travel style preference
    @Column(name = "travel_style", length = 20)
    @Pattern(regexp = "budget|comfort|luxury|adventure", 
             message = "Travel style must be one of: budget, comfort, luxury, adventure")
    private String travelStyle;
    
    // Activity preferences
    @ElementCollection
    @CollectionTable(name = "user_preferred_activities", 
                     joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "activity")
    @Builder.Default
    private List<String> preferredActivities = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "user_avoided_activities", 
                     joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "activity")
    @Builder.Default
    private List<String> avoidedActivities = new ArrayList<>();
    
    // Special requirements
    @Column(name = "accessibility_required")
    @Builder.Default
    private Boolean accessibilityRequired = false;
    
    @ElementCollection
    @CollectionTable(name = "user_dietary_restrictions", 
                     joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "restriction")
    @Builder.Default
    private List<String> dietaryRestrictions = new ArrayList<>();
    
    // Environmental preferences
    @Column(name = "climate_preference", length = 20)
    @Pattern(regexp = "tropical|temperate|cold|varied|any", 
             message = "Climate preference must be one of: tropical, temperate, cold, varied, any")
    private String climatePreference;
    
    @ElementCollection
    @CollectionTable(name = "user_language_preferences", 
                     joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "language")
    @Builder.Default
    private List<String> languagePreferences = new ArrayList<>();
    
    // Optimization weights (0.0 to 1.0) for multi-criteria decision analysis
    @Column(name = "budget_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Budget importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Budget importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal budgetImportance = BigDecimal.valueOf(0.7);
    
    @Column(name = "activity_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Activity importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Activity importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal activityImportance = BigDecimal.valueOf(0.8);
    
    @Column(name = "weather_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Weather importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Weather importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal weatherImportance = BigDecimal.valueOf(0.6);
    
    @Column(name = "convenience_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Convenience importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Convenience importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal convenienceImportance = BigDecimal.valueOf(0.5);
    
    @Column(name = "climate_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Climate importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Climate importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal climateImportance = BigDecimal.valueOf(0.6);
    
    @Column(name = "accessibility_importance", precision = 3, scale = 2)
    @DecimalMin(value = "0.00", message = "Accessibility importance must be between 0 and 1")
    @DecimalMax(value = "1.00", message = "Accessibility importance must be between 0 and 1")
    @Builder.Default
    private BigDecimal accessibilityImportance = BigDecimal.valueOf(0.5);
    
    // User profile information
    @Column(name = "home_location", length = 100)
    private String homeLocation;
    
    @ElementCollection
    @CollectionTable(name = "user_passport_countries", 
                     joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "country_code")
    @Builder.Default
    private List<String> passportCountries = new ArrayList<>();
    
    // Audit fields
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    // Helper methods for optimization calculations
    public BigDecimal calculateBudgetFlexibility() {
        if (maxBudget == null || minBudget == null) {
            return BigDecimal.ZERO;
        }
        return maxBudget.subtract(minBudget).divide(maxBudget, 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public BigDecimal getEffectiveBudget() {
        return idealBudget != null ? idealBudget : 
               (maxBudget != null ? maxBudget : BigDecimal.valueOf(2000));
    }
    
    public Integer getEffectiveDuration() {
        return idealDays != null ? idealDays : 
               (maxDays != null ? maxDays : 7);
    }
    
    public boolean hasActivity(String activity) {
        return preferredActivities.contains(activity.toLowerCase());
    }
    
    public boolean avoidsActivity(String activity) {
        return avoidedActivities.contains(activity.toLowerCase());
    }
}