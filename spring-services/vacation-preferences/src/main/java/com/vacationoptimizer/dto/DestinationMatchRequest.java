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
 * Request DTO for destination matching and recommendations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DestinationMatchRequest {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @DecimalMin(value = "100.00", message = "Budget must be at least $100")
    @DecimalMax(value = "50000.00", message = "Budget cannot exceed $50,000")
    private BigDecimal budget;
    
    @Builder.Default
    private List<@NotBlank String> preferredActivities = new ArrayList<>();
    
    @Pattern(regexp = "budget|comfort|luxury|adventure", 
             message = "Travel style must be one of: budget, comfort, luxury, adventure")
    private String travelStyle;
    
    @Pattern(regexp = "spring|summer|fall|winter|any", 
             message = "Season must be one of: spring, summer, fall, winter, any")
    private String season;
    
    @Min(value = 1, message = "Duration must be at least 1 day")
    @Max(value = 365, message = "Duration cannot exceed 365 days")
    private Integer duration;
    
    @Size(max = 100, message = "Climate preference cannot exceed 100 characters")
    private String climatePreference;
    
    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 50, message = "Limit cannot exceed 50")
    @Builder.Default
    private Integer limit = 10;
}