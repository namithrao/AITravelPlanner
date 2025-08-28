package com.vacationoptimizer.exception;

/**
 * Exception thrown when user preferences are not found in the system.
 */
public class UserPreferencesNotFoundException extends RuntimeException {
    
    public UserPreferencesNotFoundException(String message) {
        super(message);
    }
    
    public UserPreferencesNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static UserPreferencesNotFoundException forUser(String userId) {
        return new UserPreferencesNotFoundException("User preferences not found for user: " + userId);
    }
}