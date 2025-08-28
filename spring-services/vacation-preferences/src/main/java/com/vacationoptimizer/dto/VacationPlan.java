package com.vacationoptimizer.dto;

import lombok.Builder;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class VacationPlan {
    @NotBlank(message = "Destination is required")
    private String destination;
    
    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future")
    private LocalDate endDate;
    
    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.01", message = "Estimated cost must be positive")
    private BigDecimal estimatedCost;
    
    private List<String> activities;
    private String climate;
    private String accommodationType;
    private String transportation;
    private List<String> accessibilityFeatures;
    private String description;
    
    // Additional fields that might be referenced in the service
    private BigDecimal totalBudget;
    private Integer duration;
    
    // Helper methods
    public BigDecimal calculateTotalCost() {
        return estimatedCost != null ? estimatedCost : BigDecimal.ZERO;
    }
    
    public BigDecimal getTotalBudget() {
        return totalBudget != null ? totalBudget : estimatedCost;
    }
}