package com.vacationoptimizer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Result of vacation optimization algorithms containing scores, recommendations,
 * budget allocation suggestions, and improvement areas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OptimizationResult {
    
    // Overall optimization metrics
    private BigDecimal optimizationScore; // 0-100 overall score
    private Boolean isValid;
    private String status; // OPTIMAL, GOOD, NEEDS_IMPROVEMENT, INVALID
    
    // Budget analysis
    private BigDecimal totalBudget;
    private BigDecimal estimatedCost;
    private String budgetStatus; // UNDER_BUDGET, ON_BUDGET, OVER_BUDGET
    private BigDecimal budgetUtilization; // percentage of budget used
    
    // Budget allocation recommendations
    private BigDecimal accommodationAllocation;
    private BigDecimal transportationAllocation;
    private BigDecimal activityAllocation;
    private BigDecimal foodAllocation;
    private BigDecimal miscellaneousAllocation;
    
    // Allocation percentages
    private BigDecimal accommodationPercent;
    private BigDecimal transportationPercent;
    private BigDecimal activityPercent;
    private BigDecimal foodPercent;
    private BigDecimal miscellaneousPercent;
    
    // Preference matching scores (0-100)
    private BigDecimal activityMatch;
    private BigDecimal climateSuitability;
    private BigDecimal durationMatch;
    private BigDecimal convenienceScore;
    private BigDecimal accessibilityScore;
    
    // Issues and recommendations
    @Builder.Default
    private List<String> issues = new ArrayList<>();
    
    @Builder.Default
    private List<String> recommendations = new ArrayList<>();
    
    @Builder.Default
    private List<String> suggestions = new ArrayList<>();
    
    @Builder.Default
    private List<String> savingTips = new ArrayList<>();
    
    // Value enhancement opportunities
    @Builder.Default
    private List<ValueRecommendation> valueRecommendations = new ArrayList<>();
    
    // Alternative options
    @Builder.Default
    private List<VacationPlan> alternatives = new ArrayList<>();
    
    // Timing and seasonal advice
    private String timingAdvice;
    private String bestTimeToVisit;
    private String seasonalConsiderations;
    
    // Detailed scoring breakdown
    @Builder.Default
    private Map<String, BigDecimal> detailedScores = new HashMap<>();
    
    // Optimization metadata
    private String optimizationAlgorithm;
    private Long processingTimeMs;
    private String version;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValueRecommendation {
        private String type; // ACCOMMODATION, TRANSPORTATION, ACTIVITY, DINING
        private String description;
        private BigDecimal estimatedCost;
        private BigDecimal potentialSavings;
        private String priority; // HIGH, MEDIUM, LOW
        private String reasoning;
    }
    
    // Helper methods
    public void addIssue(String issue) {
        this.issues.add(issue);
    }
    
    public void addRecommendation(String recommendation) {
        this.recommendations.add(recommendation);
    }
    
    public void addSuggestion(String suggestion) {
        this.suggestions.add(suggestion);
    }
    
    public void addSavingTip(String tip) {
        this.savingTips.add(tip);
    }
    
    public void addDetailedScore(String category, BigDecimal score) {
        this.detailedScores.put(category, score);
    }
    
    public BigDecimal getBudgetRemaining() {
        if (totalBudget == null || estimatedCost == null) {
            return BigDecimal.ZERO;
        }
        return totalBudget.subtract(estimatedCost);
    }
    
    public boolean isBudgetExceeded() {
        return "OVER_BUDGET".equals(budgetStatus);
    }
    
    public boolean needsImprovement() {
        return optimizationScore != null && optimizationScore.compareTo(BigDecimal.valueOf(60)) < 0;
    }
    
    public String getOptimizationGrade() {
        if (optimizationScore == null) return "N/A";
        
        BigDecimal score = optimizationScore;
        if (score.compareTo(BigDecimal.valueOf(90)) >= 0) return "A";
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) return "B";
        if (score.compareTo(BigDecimal.valueOf(70)) >= 0) return "C";
        if (score.compareTo(BigDecimal.valueOf(60)) >= 0) return "D";
        return "F";
    }
}