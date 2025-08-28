package com.vacationoptimizer.util;

import com.vacationoptimizer.dto.VacationPlan;
import com.vacationoptimizer.dto.VacationValidationRequest;
import com.vacationoptimizer.model.UserPreferences;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class TestDataBuilder {

    public static UserPreferences.UserPreferencesBuilder defaultUserPreferences() {
        return UserPreferences.builder()
                .userId("test-user-123")
                .maxBudget(BigDecimal.valueOf(5000))
                .preferredActivities(Arrays.asList("hiking", "museums", "beaches"))
                .budgetImportance(BigDecimal.valueOf(0.8))
                .activityImportance(BigDecimal.valueOf(0.7))
                .climateImportance(BigDecimal.valueOf(0.6))
                .accessibilityImportance(BigDecimal.valueOf(0.5));
    }

    public static VacationPlan.VacationPlanBuilder defaultVacationPlan() {
        return VacationPlan.builder()
                .destination("Costa Rica")
                .startDate(LocalDate.now().plusDays(30))
                .endDate(LocalDate.now().plusDays(37))
                .estimatedCost(BigDecimal.valueOf(4500))
                .activities(Arrays.asList("hiking", "beaches", "wildlife"))
                .climate("tropical");
    }

    public static VacationValidationRequest.VacationValidationRequestBuilder defaultValidationRequest() {
        return VacationValidationRequest.builder()
                .userId("test-user-123")
                .vacationPlan(defaultVacationPlan().build());
    }

    public static UserPreferences budgetConstrainedPreferences() {
        return defaultUserPreferences()
                .maxBudget(BigDecimal.valueOf(2000))
                .budgetImportance(BigDecimal.valueOf(0.9))
                .build();
    }

    public static UserPreferences activityFocusedPreferences() {
        return defaultUserPreferences()
                .activityImportance(BigDecimal.valueOf(0.9))
                .preferredActivities(Arrays.asList("hiking", "climbing", "kayaking", "cycling"))
                .build();
    }

    public static VacationPlan expensiveVacationPlan() {
        return defaultVacationPlan()
                .destination("Switzerland")
                .estimatedCost(BigDecimal.valueOf(8000))
                .activities(Arrays.asList("skiing", "luxury-hotels"))
                .climate("alpine")
                .build();
    }

    public static VacationPlan budgetFriendlyVacationPlan() {
        return defaultVacationPlan()
                .destination("Thailand")
                .estimatedCost(BigDecimal.valueOf(2500))
                .activities(Arrays.asList("beaches", "temples", "street-food"))
                .climate("tropical")
                .build();
    }

    public static VacationPlan shortVacationPlan() {
        return defaultVacationPlan()
                .startDate(LocalDate.now().plusDays(30))
                .endDate(LocalDate.now().plusDays(31))  // Only 1 day
                .build();
    }

    public static VacationPlan pastDatesVacationPlan() {
        return defaultVacationPlan()
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().minusDays(5))
                .build();
    }

    public static VacationPlan invalidDatesVacationPlan() {
        return defaultVacationPlan()
                .startDate(LocalDate.now().plusDays(37))  // Start after end
                .endDate(LocalDate.now().plusDays(30))
                .build();
    }

    public static List<String> largeActivityList() {
        return Arrays.asList(
                "hiking", "museums", "beaches", "skiing", "diving", "climbing",
                "kayaking", "cycling", "photography", "wine-tasting", "cooking",
                "shopping", "nightlife", "festivals", "wildlife", "architecture",
                "sailing", "fishing", "surfing", "snowboarding", "horseback-riding",
                "paragliding", "bungee-jumping", "meditation", "yoga"
        );
    }

    public static UserPreferences invalidBudgetPreferences() {
        return defaultUserPreferences()
                .maxBudget(BigDecimal.valueOf(50))  // Below minimum
                .build();
    }

    public static UserPreferences invalidImportanceWeightPreferences() {
        return defaultUserPreferences()
                .budgetImportance(BigDecimal.valueOf(1.5))  // Above maximum
                .build();
    }
}