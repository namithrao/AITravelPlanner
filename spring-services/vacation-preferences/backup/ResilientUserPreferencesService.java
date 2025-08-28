package com.vacationoptimizer.service;

import com.vacationoptimizer.exception.UserPreferencesNotFoundException;
import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.repository.UserPreferencesRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResilientUserPreferencesService {

    private final UserPreferencesRepository userPreferencesRepository;
    private final PreferencesService preferencesService;

    @Cacheable(value = "userPreferences", key = "#userId")
    @CircuitBreaker(name = "preference-service", fallbackMethod = "getUserPreferencesFallback")
    @Retry(name = "preference-service")
    @RateLimiter(name = "api")
    @Transactional(readOnly = true)
    public UserPreferences getUserPreferences(String userId) {
        log.debug("Fetching user preferences for userId: {}", userId);
        return preferencesService.getUserPreferences(userId);
    }

    @CacheEvict(value = "userPreferences", key = "#userPreferences.userId")
    @CircuitBreaker(name = "preference-service", fallbackMethod = "createUserPreferencesFallback")
    @Retry(name = "preference-service")
    @RateLimiter(name = "api")
    @Transactional
    public UserPreferences createUserPreferences(UserPreferences userPreferences) {
        log.info("Creating user preferences for userId: {}", userPreferences.getUserId());
        return preferencesService.createUserPreferences(userPreferences);
    }

    @CacheEvict(value = "userPreferences", key = "#userId")
    @CircuitBreaker(name = "preference-service", fallbackMethod = "updateUserPreferencesFallback")
    @Retry(name = "preference-service")
    @RateLimiter(name = "api")
    @Transactional
    public UserPreferences updateUserPreferences(String userId, UserPreferences userPreferences) {
        log.info("Updating user preferences for userId: {}", userId);
        return preferencesService.updateUserPreferences(userId, userPreferences);
    }

    @CacheEvict(value = "userPreferences", key = "#userId")
    @CircuitBreaker(name = "preference-service", fallbackMethod = "deleteUserPreferencesFallback")
    @Retry(name = "preference-service")
    @RateLimiter(name = "api")
    @Transactional
    public void deleteUserPreferences(String userId) {
        log.info("Deleting user preferences for userId: {}", userId);
        preferencesService.deleteUserPreferences(userId);
    }

    // Fallback methods
    public UserPreferences getUserPreferencesFallback(String userId, Exception ex) {
        log.warn("Fallback: getUserPreferences for userId: {} - Error: {}", userId, ex.getMessage());
        
        // Try to get from cache or return default preferences
        Optional<UserPreferences> cached = getCachedPreferences(userId);
        if (cached.isPresent()) {
            log.info("Returning cached preferences for userId: {}", userId);
            return cached.get();
        }
        
        // Return default preferences if no cache available
        log.info("Returning default preferences for userId: {}", userId);
        return getDefaultPreferences(userId);
    }

    public UserPreferences createUserPreferencesFallback(UserPreferences userPreferences, Exception ex) {
        log.error("Fallback: createUserPreferences failed for userId: {} - Error: {}", 
            userPreferences.getUserId(), ex.getMessage());
        throw new RuntimeException("Service temporarily unavailable. Please try again later.", ex);
    }

    public UserPreferences updateUserPreferencesFallback(String userId, UserPreferences userPreferences, Exception ex) {
        log.error("Fallback: updateUserPreferences failed for userId: {} - Error: {}", userId, ex.getMessage());
        throw new RuntimeException("Service temporarily unavailable. Please try again later.", ex);
    }

    public void deleteUserPreferencesFallback(String userId, Exception ex) {
        log.error("Fallback: deleteUserPreferences failed for userId: {} - Error: {}", userId, ex.getMessage());
        throw new RuntimeException("Service temporarily unavailable. Please try again later.", ex);
    }

    private Optional<UserPreferences> getCachedPreferences(String userId) {
        try {
            // This would typically check the cache directly
            // For now, we'll just return empty to trigger default preferences
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to retrieve cached preferences for userId: {}", userId);
            return Optional.empty();
        }
    }

    private UserPreferences getDefaultPreferences(String userId) {
        return UserPreferences.builder()
            .userId(userId)
            .maxBudget(java.math.BigDecimal.valueOf(5000))
            .budgetImportance(java.math.BigDecimal.valueOf(0.7))
            .activityImportance(java.math.BigDecimal.valueOf(0.8))
            .climateImportance(java.math.BigDecimal.valueOf(0.6))
            .accessibilityImportance(java.math.BigDecimal.valueOf(0.5))
            .build();
    }
}