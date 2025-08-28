package com.vacationoptimizer.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class DestinationRecommendation {
    private String destination;
    private String country;
    private BigDecimal matchScore;
    private BigDecimal estimatedCost;
    private List<String> suggestedActivities;
    private String climate;
    private String description;
    private List<String> highlights;
    private String bestTimeToVisit;
    private BigDecimal averageTemperature;
    private List<String> accessibilityFeatures;
    private String reason;
}