package com.vacationoptimizer.service;

import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.dto.VacationPlan;
import com.vacationoptimizer.dto.OptimizationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Advanced vacation optimization service implementing multi-criteria decision analysis,
 * budget optimization, and preference matching algorithms.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VacationOptimizationService {

    private final PreferencesService preferencesService;

    /**
     * Validate vacation plan against user preferences and constraints.
     */
    public OptimizationResult validateVacationPlan(String userId, VacationPlan vacationPlan) {
        log.info("Validating vacation plan for user: {} to destination: {}", userId, vacationPlan.getDestination());
        
        long startTime = System.currentTimeMillis();
        UserPreferences preferences = preferencesService.getUserPreferences(userId);
        
        OptimizationResult.OptimizationResultBuilder resultBuilder = OptimizationResult.builder()
                .optimizationAlgorithm("VALIDATION_MCDA_v1.0")
                .version("1.0");
        
        try {
            // Budget validation
            validateBudget(vacationPlan, preferences, resultBuilder);
            
            // Activity matching
            calculateActivityMatch(vacationPlan, preferences, resultBuilder);
            
            // Duration validation
            validateDuration(vacationPlan, preferences, resultBuilder);
            
            // Climate suitability
            calculateClimateSuitability(vacationPlan, preferences, resultBuilder);
            
            // Accessibility validation
            validateAccessibility(vacationPlan, preferences, resultBuilder);
            
            // Calculate overall score using weighted MCDA
            calculateOverallScore(preferences, resultBuilder);
            
            // Determine validation status
            determineValidationStatus(resultBuilder);
            
            // Generate recommendations
            generateRecommendations(vacationPlan, preferences, resultBuilder);
            
        } catch (Exception e) {
            log.error("Error validating vacation plan for user {}: {}", userId, e.getMessage());
            resultBuilder.isValid(false)
                        .status("ERROR")
                        .optimizationScore(BigDecimal.ZERO);
            resultBuilder.addIssue("Validation failed due to system error");
        }
        
        long processingTime = System.currentTimeMillis() - startTime;
        resultBuilder.processingTimeMs(processingTime);
        
        OptimizationResult result = resultBuilder.build();
        log.info("Validation completed for user {} in {}ms with score: {}", 
                userId, processingTime, result.getOptimizationScore());
        
        return result;
    }

    /**
     * Optimize vacation options within budget constraints using multi-criteria analysis.
     */
    public OptimizationResult optimizeVacationBudget(String userId, VacationPlan basePlan) {
        log.info("Optimizing vacation budget for user: {} with budget: {}", userId, basePlan.getTotalBudget());
        
        long startTime = System.currentTimeMillis();
        UserPreferences preferences = preferencesService.getUserPreferences(userId);
        
        OptimizationResult.OptimizationResultBuilder resultBuilder = OptimizationResult.builder()
                .optimizationAlgorithm("BUDGET_OPTIMIZATION_MCDA_v1.0")
                .version("1.0")
                .totalBudget(basePlan.getTotalBudget() != null ? basePlan.getTotalBudget() : preferences.getEffectiveBudget());
        
        try {
            // Calculate optimal budget allocation
            calculateOptimalBudgetAllocation(basePlan, preferences, resultBuilder);
            
            // Generate value enhancement suggestions
            generateValueEnhancements(basePlan, preferences, resultBuilder);
            
            // Calculate timing recommendations
            generateTimingAdvice(basePlan, preferences, resultBuilder);
            
            // Generate money-saving tips
            generateSavingTips(basePlan, preferences, resultBuilder);
            
            // Calculate optimization score
            calculateBudgetOptimizationScore(basePlan, preferences, resultBuilder);
            
            // Generate alternative options
            generateAlternativeOptions(basePlan, preferences, resultBuilder);
            
        } catch (Exception e) {
            log.error("Error optimizing vacation budget for user {}: {}", userId, e.getMessage());
            resultBuilder.optimizationScore(BigDecimal.ZERO)
                        .status("ERROR");
        }
        
        long processingTime = System.currentTimeMillis() - startTime;
        resultBuilder.processingTimeMs(processingTime);
        
        OptimizationResult result = resultBuilder.build();
        log.info("Budget optimization completed for user {} in {}ms with score: {}", 
                userId, processingTime, result.getOptimizationScore());
        
        return result;
    }

    /**
     * Validate budget constraints and set budget status.
     */
    private void validateBudget(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        BigDecimal planCost = plan.calculateTotalCost();
        BigDecimal maxBudget = prefs.getMaxBudget();
        
        builder.estimatedCost(planCost);
        
        if (maxBudget != null && planCost != null) {
            BigDecimal utilization = planCost.divide(maxBudget, 4, RoundingMode.HALF_UP);
            builder.budgetUtilization(utilization.multiply(BigDecimal.valueOf(100)));
            
            if (planCost.compareTo(maxBudget) > 0) {
                builder.budgetStatus("OVER_BUDGET");
                BigDecimal overage = planCost.subtract(maxBudget);
                builder.addIssue(String.format("Budget exceeded by $%.2f", overage));
                builder.addRecommendation("Consider reducing accommodation or activity costs");
            } else if (planCost.compareTo(maxBudget.multiply(BigDecimal.valueOf(0.9))) > 0) {
                builder.budgetStatus("ON_BUDGET");
                builder.addSuggestion("Budget is well utilized");
            } else {
                builder.budgetStatus("UNDER_BUDGET");
                BigDecimal remaining = maxBudget.subtract(planCost);
                builder.addSuggestion(String.format("$%.2f remaining - consider upgrading accommodations or adding activities", remaining));
            }
        } else {
            builder.budgetStatus("UNKNOWN");
        }
    }

    /**
     * Calculate activity preference matching score.
     */
    private void calculateActivityMatch(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        List<String> preferredActivities = prefs.getPreferredActivities();
        List<String> avoidedActivities = prefs.getAvoidedActivities();
        List<String> plannedActivities = plan.getPlannedActivities();
        
        if (preferredActivities == null || plannedActivities == null || preferredActivities.isEmpty()) {
            builder.activityMatch(BigDecimal.valueOf(70)); // Default neutral score
            return;
        }
        
        // Calculate match using Jaccard similarity coefficient
        Set<String> preferred = new HashSet<>(preferredActivities);
        Set<String> planned = plannedActivities.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        // Count matches
        long matches = preferred.stream()
                .mapToLong(activity -> planned.stream()
                        .anyMatch(p -> p.contains(activity.toLowerCase())) ? 1 : 0)
                .sum();
        
        // Count conflicts with avoided activities
        long conflicts = 0;
        if (avoidedActivities != null) {
            conflicts = avoidedActivities.stream()
                    .mapToLong(avoided -> planned.stream()
                            .anyMatch(p -> p.contains(avoided.toLowerCase())) ? 1 : 0)
                    .sum();
        }
        
        // Calculate score (0-100)
        double matchRatio = preferred.isEmpty() ? 0.7 : (double) matches / preferred.size();
        double conflictPenalty = conflicts * 0.2; // 20% penalty per conflict
        double score = Math.max(0, (matchRatio - conflictPenalty) * 100);
        
        builder.activityMatch(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        
        if (score < 50) {
            builder.addIssue("Low activity preference match");
            builder.addRecommendation("Consider adding activities that match your interests: " + 
                    String.join(", ", preferredActivities));
        }
        
        if (conflicts > 0) {
            builder.addIssue("Plan includes activities you typically avoid");
        }
    }

    /**
     * Validate duration against preferences.
     */
    private void validateDuration(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        Integer planDuration = plan.getActualDuration();
        Integer idealDays = prefs.getIdealDays();
        Integer maxDays = prefs.getMaxDays();
        
        if (planDuration == null) {
            builder.durationMatch(BigDecimal.valueOf(70)); // Default neutral score
            return;
        }
        
        double score = 100.0;
        
        if (idealDays != null) {
            double deviation = Math.abs(planDuration - idealDays) / (double) idealDays;
            score = Math.max(0, 100 - (deviation * 50)); // 50% penalty for 100% deviation
        }
        
        if (maxDays != null && planDuration > maxDays) {
            builder.addIssue(String.format("Duration (%d days) exceeds your maximum preference (%d days)", 
                    planDuration, maxDays));
            score *= 0.5; // 50% penalty for exceeding max
        }
        
        builder.durationMatch(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Calculate climate suitability score.
     */
    private void calculateClimateSuitability(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        String climatePreference = prefs.getClimatePreference();
        String expectedWeather = plan.getExpectedWeather();
        
        if (climatePreference == null || "any".equals(climatePreference)) {
            builder.climateSuitability(BigDecimal.valueOf(80)); // Neutral score
            return;
        }
        
        double score = 70.0; // Default score
        
        if (expectedWeather != null) {
            String weather = expectedWeather.toLowerCase();
            String preference = climatePreference.toLowerCase();
            
            // Simple matching logic (can be enhanced with weather APIs)
            if (weather.contains(preference) || 
                (preference.equals("temperate") && (weather.contains("mild") || weather.contains("moderate"))) ||
                (preference.equals("tropical") && (weather.contains("warm") || weather.contains("hot"))) ||
                (preference.equals("cold") && (weather.contains("cool") || weather.contains("cold")))) {
                score = 95.0;
            } else if (preference.equals("varied")) {
                score = 85.0; // Varied preference is more flexible
            }
        }
        
        builder.climateSuitability(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        
        if (score < 60) {
            builder.addRecommendation("Consider the climate preference mismatch for this destination");
        }
    }

    /**
     * Validate accessibility requirements.
     */
    private void validateAccessibility(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        Boolean accessibilityRequired = prefs.getAccessibilityRequired();
        Boolean accessibilityFriendly = plan.getAccessibilityFriendly();
        
        double score = 100.0;
        
        if (Boolean.TRUE.equals(accessibilityRequired)) {
            if (Boolean.FALSE.equals(accessibilityFriendly)) {
                score = 20.0;
                builder.addIssue("Destination may not meet accessibility requirements");
                builder.addRecommendation("Verify accessibility features before booking");
            } else if (accessibilityFriendly == null) {
                score = 60.0;
                builder.addRecommendation("Confirm accessibility features with accommodation and activity providers");
            }
        }
        
        builder.accessibilityScore(BigDecimal.valueOf(score));
    }

    /**
     * Calculate overall optimization score using weighted MCDA.
     */
    private void calculateOverallScore(UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        // Get individual scores
        BigDecimal activityScore = builder.build().getActivityMatch() != null ? 
                builder.build().getActivityMatch() : BigDecimal.valueOf(70);
        BigDecimal climateScore = builder.build().getClimateSuitability() != null ? 
                builder.build().getClimateSuitability() : BigDecimal.valueOf(70);
        BigDecimal durationScore = builder.build().getDurationMatch() != null ? 
                builder.build().getDurationMatch() : BigDecimal.valueOf(70);
        
        // Budget score based on utilization
        BigDecimal budgetScore = BigDecimal.valueOf(70); // Default
        String budgetStatus = builder.build().getBudgetStatus();
        if ("UNDER_BUDGET".equals(budgetStatus)) budgetScore = BigDecimal.valueOf(85);
        else if ("ON_BUDGET".equals(budgetStatus)) budgetScore = BigDecimal.valueOf(95);
        else if ("OVER_BUDGET".equals(budgetStatus)) budgetScore = BigDecimal.valueOf(30);
        
        // Get weights
        BigDecimal budgetWeight = prefs.getBudgetImportance() != null ? prefs.getBudgetImportance() : BigDecimal.valueOf(0.7);
        BigDecimal activityWeight = prefs.getActivityImportance() != null ? prefs.getActivityImportance() : BigDecimal.valueOf(0.8);
        BigDecimal weatherWeight = prefs.getWeatherImportance() != null ? prefs.getWeatherImportance() : BigDecimal.valueOf(0.6);
        BigDecimal convenienceWeight = prefs.getConvenienceImportance() != null ? prefs.getConvenienceImportance() : BigDecimal.valueOf(0.5);
        
        // Calculate weighted score
        BigDecimal totalWeight = budgetWeight.add(activityWeight).add(weatherWeight).add(convenienceWeight);
        BigDecimal weightedScore = budgetScore.multiply(budgetWeight)
                .add(activityScore.multiply(activityWeight))
                .add(climateScore.multiply(weatherWeight))
                .add(durationScore.multiply(convenienceWeight))
                .divide(totalWeight, 2, RoundingMode.HALF_UP);
        
        builder.optimizationScore(weightedScore);
        
        // Add detailed scores for transparency
        builder.addDetailedScore("budget", budgetScore);
        builder.addDetailedScore("activities", activityScore);
        builder.addDetailedScore("climate", climateScore);
        builder.addDetailedScore("duration", durationScore);
    }

    /**
     * Determine overall validation status.
     */
    private void determineValidationStatus(OptimizationResult.OptimizationResultBuilder builder) {
        BigDecimal score = builder.build().getOptimizationScore();
        boolean overBudget = "OVER_BUDGET".equals(builder.build().getBudgetStatus());
        
        if (overBudget) {
            builder.isValid(false).status("OVER_BUDGET");
        } else if (score.compareTo(BigDecimal.valueOf(80)) >= 0) {
            builder.isValid(true).status("OPTIMAL");
        } else if (score.compareTo(BigDecimal.valueOf(60)) >= 0) {
            builder.isValid(true).status("GOOD");
        } else {
            builder.isValid(false).status("NEEDS_IMPROVEMENT");
        }
    }

    /**
     * Generate personalized recommendations based on analysis.
     */
    private void generateRecommendations(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        // Activity recommendations
        if (builder.build().getActivityMatch().compareTo(BigDecimal.valueOf(70)) < 0) {
            List<String> preferred = prefs.getPreferredActivities();
            if (preferred != null && !preferred.isEmpty()) {
                String activities = preferred.stream().limit(3).collect(Collectors.joining(", "));
                builder.addRecommendation("Add activities matching your interests: " + activities);
            }
        }
        
        // Budget recommendations
        if ("OVER_BUDGET".equals(builder.build().getBudgetStatus())) {
            builder.addRecommendation("Consider traveling during shoulder season for better rates");
            builder.addRecommendation("Look for accommodation outside city center");
            builder.addRecommendation("Mix expensive attractions with free activities");
        }
        
        // General recommendations
        builder.addRecommendation("Book flights 6-8 weeks in advance for best prices");
        builder.addRecommendation("Consider travel insurance for international trips");
        
        if (Boolean.TRUE.equals(prefs.getAccessibilityRequired())) {
            builder.addRecommendation("Contact accommodations directly to confirm accessibility features");
        }
    }

    /**
     * Calculate optimal budget allocation using industry best practices.
     */
    private void calculateOptimalBudgetAllocation(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        BigDecimal totalBudget = builder.build().getTotalBudget();
        String travelStyle = prefs.getTravelStyle() != null ? prefs.getTravelStyle() : "comfort";
        
        // Budget allocation percentages based on travel style
        Map<String, Double> accommodationPercent = Map.of(
                "budget", 0.25, "comfort", 0.35, "luxury", 0.45, "adventure", 0.20
        );
        Map<String, Double> transportationPercent = Map.of(
                "budget", 0.35, "comfort", 0.25, "luxury", 0.20, "adventure", 0.30
        );
        Map<String, Double> activityPercent = Map.of(
                "budget", 0.20, "comfort", 0.20, "luxury", 0.15, "adventure", 0.35
        );
        Map<String, Double> foodPercent = Map.of(
                "budget", 0.15, "comfort", 0.15, "luxury", 0.15, "adventure", 0.10
        );
        Map<String, Double> miscPercent = Map.of(
                "budget", 0.05, "comfort", 0.05, "luxury", 0.05, "adventure", 0.05
        );
        
        double accPercent = accommodationPercent.getOrDefault(travelStyle, 0.35);
        double transPercent = transportationPercent.getOrDefault(travelStyle, 0.25);
        double actPercent = activityPercent.getOrDefault(travelStyle, 0.20);
        double fPercent = foodPercent.getOrDefault(travelStyle, 0.15);
        double mPercent = miscPercent.getOrDefault(travelStyle, 0.05);
        
        builder.accommodationAllocation(totalBudget.multiply(BigDecimal.valueOf(accPercent)))
               .transportationAllocation(totalBudget.multiply(BigDecimal.valueOf(transPercent)))
               .activityAllocation(totalBudget.multiply(BigDecimal.valueOf(actPercent)))
               .foodAllocation(totalBudget.multiply(BigDecimal.valueOf(fPercent)))
               .miscellaneousAllocation(totalBudget.multiply(BigDecimal.valueOf(mPercent)))
               .accommodationPercent(BigDecimal.valueOf(accPercent * 100))
               .transportationPercent(BigDecimal.valueOf(transPercent * 100))
               .activityPercent(BigDecimal.valueOf(actPercent * 100))
               .foodPercent(BigDecimal.valueOf(fPercent * 100))
               .miscellaneousPercent(BigDecimal.valueOf(mPercent * 100));
    }

    /**
     * Generate value enhancement suggestions.
     */
    private void generateValueEnhancements(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        builder.addSuggestion("Book accommodations with kitchen facilities to save on dining costs");
        builder.addSuggestion("Use public transportation or walk when possible");
        builder.addSuggestion("Look for city passes that include multiple attractions");
        builder.addSuggestion("Mix expensive attractions with free activities like parks and museums");
        
        if ("luxury".equals(prefs.getTravelStyle())) {
            builder.addSuggestion("Consider upgrading to premium accommodations for better value");
            builder.addSuggestion("Book experiences and tours in advance for exclusivity");
        } else if ("budget".equals(prefs.getTravelStyle())) {
            builder.addSuggestion("Stay in hostels or shared accommodations");
            builder.addSuggestion("Cook meals or eat at local markets");
            builder.addSuggestion("Use budget airlines and book in advance");
        }
    }

    /**
     * Generate timing and seasonal advice.
     */
    private void generateTimingAdvice(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        builder.timingAdvice("Book flights 6-8 weeks in advance for best prices");
        builder.bestTimeToVisit("Consider shoulder season (spring/fall) for better weather and fewer crowds");
        builder.seasonalConsiderations("Check local weather patterns and peak tourist seasons");
    }

    /**
     * Generate money-saving tips.
     */
    private void generateSavingTips(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        builder.addSavingTip("Use hotel loyalty programs for upgrades and benefits");
        builder.addSavingTip("Eat at local restaurants away from tourist areas");
        builder.addSavingTip("Book activities directly with providers to avoid markup");
        builder.addSavingTip("Use travel reward credit cards for purchases");
        builder.addSavingTip("Consider package deals for flights and hotels");
    }

    /**
     * Calculate budget optimization score.
     */
    private void calculateBudgetOptimizationScore(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        // Base score calculation (simplified for demonstration)
        BigDecimal score = BigDecimal.valueOf(75); // Base score
        
        // Adjust based on budget utilization
        BigDecimal utilization = builder.build().getBudgetUtilization();
        if (utilization != null) {
            if (utilization.compareTo(BigDecimal.valueOf(90)) <= 0 && 
                utilization.compareTo(BigDecimal.valueOf(70)) >= 0) {
                score = score.add(BigDecimal.valueOf(15)); // Optimal utilization
            }
        }
        
        builder.optimizationScore(score);
        builder.status(score.compareTo(BigDecimal.valueOf(80)) >= 0 ? "OPTIMAL" : "GOOD");
    }

    /**
     * Generate alternative vacation options.
     */
    private void generateAlternativeOptions(VacationPlan plan, UserPreferences prefs, OptimizationResult.OptimizationResultBuilder builder) {
        // Generate alternative plans (simplified implementation)
        List<VacationPlan> alternatives = new ArrayList<>();
        
        // Budget-friendly alternative
        if (!"budget".equals(prefs.getTravelStyle())) {
            VacationPlan budgetAlt = VacationPlan.builder()
                    .destination(plan.getDestination() + " (Budget Option)")
                    .totalBudget(plan.getTotalBudget().multiply(BigDecimal.valueOf(0.7)))
                    .duration(plan.getDuration())
                    .description("Budget-friendly version with hostel accommodation and local dining")
                    .build();
            alternatives.add(budgetAlt);
        }
        
        // Luxury alternative
        if (!"luxury".equals(prefs.getTravelStyle())) {
            VacationPlan luxuryAlt = VacationPlan.builder()
                    .destination(plan.getDestination() + " (Luxury Option)")
                    .totalBudget(plan.getTotalBudget().multiply(BigDecimal.valueOf(1.5)))
                    .duration(plan.getDuration())
                    .description("Premium experience with luxury accommodations and exclusive activities")
                    .build();
            alternatives.add(luxuryAlt);
        }
        
        builder.alternatives(alternatives);
    }
}