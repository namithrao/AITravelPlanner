package com.vacationoptimizer.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
public class UserPreferencesEvent extends ApplicationEvent {
    
    public enum EventType {
        CREATED, UPDATED, DELETED, ACCESSED, VALIDATION_FAILED
    }
    
    private final String userId;
    private final EventType eventType;
    private final LocalDateTime eventTimestamp;
    private final String details;
    private final String correlationId;

    public UserPreferencesEvent(Object source, String userId, EventType eventType, String details, String correlationId) {
        super(source);
        this.userId = userId;
        this.eventType = eventType;
        this.details = details;
        this.correlationId = correlationId;
        this.eventTimestamp = LocalDateTime.now();
    }
}