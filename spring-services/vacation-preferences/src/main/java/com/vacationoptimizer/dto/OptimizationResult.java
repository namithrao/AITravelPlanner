package com.vacationoptimizer.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder(toBuilder = true)
public class OptimizationResult {
    private boolean valid;
    private BigDecimal overallScore;
    private BigDecimal budgetScore;
    private BigDecimal activityScore;
    private BigDecimal climateScore;
    private BigDecimal accessibilityScore;
    private List<String> validationMessages;
    private List<String> recommendations;
    private BigDecimal optimizedBudget;
    private Map<String, BigDecimal> budgetBreakdown;
    
    // Additional fields for enhanced optimization
    private BigDecimal optimizationScore;
    private BigDecimal totalBudget;
    private String destination;
    private List<String> alternatives;
    private List<String> savingTips;
    private List<String> timingAdvice;
    private List<String> valueEnhancements;
    
    // Helper method for optimization score
    public BigDecimal getOptimizationScore() {
        return optimizationScore != null ? optimizationScore : overallScore;
    }
}