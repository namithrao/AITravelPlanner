package com.vacationoptimizer.event;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class VacationEventListener {

    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, Counter> eventCounters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Timer> eventTimers = new ConcurrentHashMap<>();

    @EventListener
    @Async
    public void handleUserPreferencesEvent(UserPreferencesEvent event) {
        log.info("UserPreferencesEvent: userId={}, eventType={}, timestamp={}, correlationId={}", 
                event.getUserId(), event.getEventType(), event.getTimestamp(), event.getCorrelationId());

        // Record metrics
        String metricName = "user.preferences.event." + event.getEventType().name().toLowerCase();
        Counter counter = eventCounters.computeIfAbsent(metricName, name ->
                Counter.builder(name)
                        .description("Count of user preferences events")
                        .tag("event_type", event.getEventType().name())
                        .register(meterRegistry));
        counter.increment();

        // Log structured event for external monitoring systems
        if (log.isInfoEnabled()) {
            log.info("STRUCTURED_EVENT user_preferences userId={} eventType={} details='{}' correlationId={} timestamp={}", 
                    event.getUserId(), event.getEventType(), event.getDetails(), 
                    event.getCorrelationId(), event.getTimestamp());
        }
    }

    @EventListener
    @Async
    public void handleVacationOptimizationEvent(VacationOptimizationEvent event) {
        log.info("VacationOptimizationEvent: userId={}, eventType={}, destination={}, processingTime={}ms, correlationId={}", 
                event.getUserId(), event.getEventType(), event.getDestination(), 
                event.getProcessingTimeMs(), event.getCorrelationId());

        // Record metrics
        String metricName = "vacation.optimization.event." + event.getEventType().name().toLowerCase();
        Counter counter = eventCounters.computeIfAbsent(metricName, name ->
                Counter.builder(name)
                        .description("Count of vacation optimization events")
                        .tag("event_type", event.getEventType().name())
                        .register(meterRegistry));
        counter.increment();

        // Record processing time for optimization events
        if (event.getEventType() == VacationOptimizationEvent.EventType.VALIDATION_COMPLETED ||
            event.getEventType() == VacationOptimizationEvent.EventType.OPTIMIZATION_COMPLETED) {
            
            String timerName = "vacation.optimization.processing.time";
            Timer timer = eventTimers.computeIfAbsent(timerName, name ->
                    Timer.builder(name)
                            .description("Processing time for vacation optimization")
                            .tag("event_type", event.getEventType().name())
                            .register(meterRegistry));
            timer.record(Duration.ofMillis(event.getProcessingTimeMs()));
        }

        // Record optimization scores
        if (event.getOptimizationScore() != null) {
            meterRegistry.gauge("vacation.optimization.score", 
                    event.getOptimizationScore().doubleValue());
        }

        // Log structured event for external monitoring systems
        if (log.isInfoEnabled()) {
            log.info("STRUCTURED_EVENT vacation_optimization userId={} eventType={} destination='{}' " +
                    "estimatedCost={} optimizationScore={} processingTimeMs={} details='{}' correlationId={} timestamp={}", 
                    event.getUserId(), event.getEventType(), event.getDestination(),
                    event.getEstimatedCost(), event.getOptimizationScore(), event.getProcessingTimeMs(),
                    event.getDetails(), event.getCorrelationId(), event.getTimestamp());
        }

        // Alert on high processing times
        if (event.getProcessingTimeMs() > 5000) {
            log.warn("HIGH_PROCESSING_TIME vacation optimization took {}ms for userId={} destination={} correlationId={}", 
                    event.getProcessingTimeMs(), event.getUserId(), event.getDestination(), event.getCorrelationId());
        }

        // Alert on low optimization scores
        if (event.getOptimizationScore() != null && event.getOptimizationScore().doubleValue() < 0.3) {
            log.warn("LOW_OPTIMIZATION_SCORE score={} for userId={} destination={} correlationId={}", 
                    event.getOptimizationScore(), event.getUserId(), event.getDestination(), event.getCorrelationId());
        }
    }
}