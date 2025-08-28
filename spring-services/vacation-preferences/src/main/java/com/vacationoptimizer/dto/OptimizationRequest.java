package com.vacationoptimizer.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

/**
 * Request DTO for vacation budget optimization.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OptimizationRequest {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @Size(max = 100, message = "Destination name cannot exceed 100 characters")
    private String destination;
    
    @DecimalMin(value = "100.00", message = "Maximum budget must be at least $100")
    @DecimalMax(value = "50000.00", message = "Maximum budget cannot exceed $50,000")
    private BigDecimal maxBudget;
    
    @Min(value = 1, message = "Duration must be at least 1 day")
    @Max(value = 365, message = "Duration cannot exceed 365 days")
    private Integer duration;
    
    @Builder.Default
    private List<@NotBlank String> activities = new ArrayList<>();
    
    @Pattern(regexp = "budget|comfort|luxury|adventure", 
             message = "Travel style must be one of: budget, comfort, luxury, adventure")
    private String travelStyle;
    
    @Pattern(regexp = "spring|summer|fall|winter|any", 
             message = "Season must be one of: spring, summer, fall, winter, any")
    private String season;
}