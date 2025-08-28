package com.vacationoptimizer.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
public class VacationOptimizationEvent extends ApplicationEvent {
    
    public enum EventType {
        VALIDATION_STARTED, VALIDATION_COMPLETED, VALIDATION_FAILED,
        OPTIMIZATION_STARTED, OPTIMIZATION_COMPLETED, OPTIMIZATION_FAILED,
        RECOMMENDATION_GENERATED
    }
    
    private final String userId;
    private final EventType eventType;
    private final LocalDateTime eventTimestamp;
    private final String destination;
    private final BigDecimal estimatedCost;
    private final BigDecimal optimizationScore;
    private final String details;
    private final String correlationId;
    private final long processingTimeMs;

    public VacationOptimizationEvent(Object source, String userId, EventType eventType, 
                                   String destination, BigDecimal estimatedCost, 
                                   BigDecimal optimizationScore, String details, 
                                   String correlationId, long processingTimeMs) {
        super(source);
        this.userId = userId;
        this.eventType = eventType;
        this.destination = destination;
        this.estimatedCost = estimatedCost;
        this.optimizationScore = optimizationScore;
        this.details = details;
        this.correlationId = correlationId;
        this.processingTimeMs = processingTimeMs;
        this.eventTimestamp = LocalDateTime.now();
    }
}