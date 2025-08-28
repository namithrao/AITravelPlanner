package com.vacationoptimizer.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publishUserPreferencesEvent(String userId, UserPreferencesEvent.EventType eventType, String details) {
        String correlationId = MDC.get("correlationId");
        UserPreferencesEvent event = new UserPreferencesEvent(this, userId, eventType, details, correlationId);
        
        log.debug("Publishing UserPreferencesEvent: userId={}, eventType={}, correlationId={}", 
                userId, eventType, correlationId);
        
        applicationEventPublisher.publishEvent(event);
    }

    public void publishVacationOptimizationEvent(String userId, VacationOptimizationEvent.EventType eventType,
                                               String destination, BigDecimal estimatedCost, 
                                               BigDecimal optimizationScore, String details, 
                                               long processingTimeMs) {
        String correlationId = MDC.get("correlationId");
        VacationOptimizationEvent event = new VacationOptimizationEvent(
                this, userId, eventType, destination, estimatedCost, 
                optimizationScore, details, correlationId, processingTimeMs);
        
        log.debug("Publishing VacationOptimizationEvent: userId={}, eventType={}, destination={}, correlationId={}", 
                userId, eventType, destination, correlationId);
        
        applicationEventPublisher.publishEvent(event);
    }
}