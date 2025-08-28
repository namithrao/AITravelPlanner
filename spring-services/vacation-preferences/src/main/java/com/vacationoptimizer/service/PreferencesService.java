package com.vacationoptimizer.service;

import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.repository.UserPreferencesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing user vacation preferences with caching and analytics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PreferencesService {

    private final UserPreferencesRepository preferencesRepository;

    /**
     * Get user preferences with fallback to defaults if not found.
     */
    @Cacheable(value = "userPreferences", key = "#userId")
    public UserPreferences getUserPreferences(String userId) {
        log.debug("Fetching preferences for user: {}", userId);
        
        return preferencesRepository.findById(userId)
                .orElseGet(() -> createDefaultPreferences(userId));
    }

    /**
     * Save or update user preferences with cache invalidation.
     */
    @Transactional
    @CacheEvict(value = "userPreferences", key = "#preferences.userId")
    public UserPreferences saveUserPreferences(UserPreferences preferences) {
        log.info("Saving preferences for user: {}", preferences.getUserId());
        
        // Validate and normalize preferences
        normalizePreferences(preferences);
        validatePreferences(preferences);
        
        // Check if this is an update or new creation
        boolean isNew = !preferencesRepository.existsByUserId(preferences.getUserId());
        
        UserPreferences saved = preferencesRepository.save(preferences);
        
        log.info("{}d preferences for user: {} with version: {}", 
                isNew ? "Create" : "Update", saved.getUserId(), saved.getVersion());
        
        return saved;
    }

    /**
     * Reset user preferences to system defaults.
     */
    @Transactional
    @CacheEvict(value = "userPreferences", key = "#userId")
    public UserPreferences resetToDefaults(String userId) {
        log.info("Resetting preferences to defaults for user: {}", userId);
        
        UserPreferences defaults = createDefaultPreferences(userId);
        return preferencesRepository.save(defaults);
    }

    /**
     * Find users with similar preferences for collaborative filtering.
     */
    @Cacheable(value = "similarUsers", key = "#userId + '_' + #limit")
    public List<String> findSimilarUsers(String userId, int limit) {
        log.debug("Finding similar users for: {} (limit: {})", userId, limit);
        
        UserPreferences userPrefs = getUserPreferences(userId);
        if (userPrefs == null) {
            return Collections.emptyList();
        }
        
        Set<String> similarUsers = new HashSet<>();
        
        // Find users with similar budget ranges
        if (userPrefs.getMaxBudget() != null && userPrefs.getMinBudget() != null) {
            BigDecimal budgetRange = userPrefs.getMaxBudget().subtract(userPrefs.getMinBudget());
            BigDecimal minBudget = userPrefs.getMinBudget().subtract(budgetRange.multiply(BigDecimal.valueOf(0.5)));
            BigDecimal maxBudget = userPrefs.getMaxBudget().add(budgetRange.multiply(BigDecimal.valueOf(0.5)));
            
            List<UserPreferences> budgetSimilar = preferencesRepository
                    .findUsersWithSimilarBudget(minBudget, maxBudget, userId);
            budgetSimilar.stream().map(UserPreferences::getUserId).forEach(similarUsers::add);
        }
        
        // Find users with similar activities
        if (userPrefs.getPreferredActivities() != null && !userPrefs.getPreferredActivities().isEmpty()) {
            List<UserPreferences> activitySimilar = preferencesRepository
                    .findUsersWithSimilarActivities(userPrefs.getPreferredActivities(), userId);
            activitySimilar.stream().map(UserPreferences::getUserId).forEach(similarUsers::add);
        }
        
        // Find users with similar travel style
        if (userPrefs.getTravelStyle() != null) {
            List<UserPreferences> styleSimilar = preferencesRepository
                    .findByTravelStyleAndUserIdNot(userPrefs.getTravelStyle(), userId);
            styleSimilar.stream().map(UserPreferences::getUserId).forEach(similarUsers::add);
        }
        
        return similarUsers.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get aggregated preference analytics for system optimization.
     */
    @Cacheable(value = "preferenceAnalytics", condition = "#result != null")
    public Map<String, Object> getPreferenceAnalytics() {
        log.debug("Computing preference analytics");
        
        Map<String, Object> analytics = new HashMap<>();
        
        try {
            // Travel style distribution
            List<Object[]> travelStyleCounts = preferencesRepository.countUsersByTravelStyle();
            Map<String, Long> travelStyleMap = travelStyleCounts.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row[0],
                            row -> (Long) row[1]
                    ));
            analytics.put("travelStyleDistribution", travelStyleMap);
            
            // Average optimization weights
            Object[] avgWeights = preferencesRepository.getAverageOptimizationWeights();
            if (avgWeights != null && avgWeights.length == 4) {
                Map<String, Double> avgWeightsMap = Map.of(
                        "budgetImportance", (Double) avgWeights[0],
                        "activityImportance", (Double) avgWeights[1],
                        "weatherImportance", (Double) avgWeights[2],
                        "convenienceImportance", (Double) avgWeights[3]
                );
                analytics.put("averageOptimizationWeights", avgWeightsMap);
            }
            
            // Total users
            long totalUsers = preferencesRepository.count();
            analytics.put("totalUsers", totalUsers);
            
            // Users with accessibility needs
            long accessibilityUsers = preferencesRepository.findByAccessibilityRequiredTrue().size();
            analytics.put("accessibilityUsers", accessibilityUsers);
            analytics.put("accessibilityPercentage", totalUsers > 0 ? (double) accessibilityUsers / totalUsers * 100 : 0);
            
            // Recently active users (last 30 days)
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            long recentlyActive = preferencesRepository.findRecentlyUpdated(thirtyDaysAgo).size();
            analytics.put("recentlyActiveUsers", recentlyActive);
            
            analytics.put("generatedAt", LocalDateTime.now());
            analytics.put("cacheTtlMinutes", 60);
            
        } catch (Exception e) {
            log.error("Error computing preference analytics: {}", e.getMessage());
            analytics.put("error", "Failed to compute analytics");
        }
        
        return analytics;
    }

    /**
     * Create default preferences for new users.
     */
    private UserPreferences createDefaultPreferences(String userId) {
        log.debug("Creating default preferences for user: {}", userId);
        
        return UserPreferences.builder()
                .userId(userId)
                .maxBudget(BigDecimal.valueOf(3000))
                .idealBudget(BigDecimal.valueOf(1500))
                .minBudget(BigDecimal.valueOf(500))
                .maxDays(10)
                .idealDays(7)
                .minDays(3)
                .travelStyle("comfort")
                .preferredActivities(new ArrayList<>(List.of("beach", "culture", "food", "sightseeing")))
                .avoidedActivities(new ArrayList<>(List.of("extreme sports")))
                .accessibilityRequired(false)
                .dietaryRestrictions(new ArrayList<>())
                .climatePreference("temperate")
                .languagePreferences(new ArrayList<>(List.of("English")))
                .budgetImportance(BigDecimal.valueOf(0.7))
                .activityImportance(BigDecimal.valueOf(0.8))
                .weatherImportance(BigDecimal.valueOf(0.6))
                .convenienceImportance(BigDecimal.valueOf(0.5))
                .passportCountries(new ArrayList<>())
                .build();
    }

    /**
     * Normalize preferences to ensure data consistency.
     */
    private void normalizePreferences(UserPreferences preferences) {
        // Normalize activity names to lowercase
        if (preferences.getPreferredActivities() != null) {
            preferences.setPreferredActivities(
                    preferences.getPreferredActivities().stream()
                            .map(String::toLowerCase)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .distinct()
                            .collect(Collectors.toList())
            );
        }
        
        if (preferences.getAvoidedActivities() != null) {
            preferences.setAvoidedActivities(
                    preferences.getAvoidedActivities().stream()
                            .map(String::toLowerCase)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .distinct()
                            .collect(Collectors.toList())
            );
        }
        
        // Normalize country codes to uppercase
        if (preferences.getPassportCountries() != null) {
            preferences.setPassportCountries(
                    preferences.getPassportCountries().stream()
                            .map(String::toUpperCase)
                            .map(String::trim)
                            .filter(s -> s.length() >= 2 && s.length() <= 3)
                            .distinct()
                            .collect(Collectors.toList())
            );
        }
        
        // Ensure budget hierarchy is maintained
        if (preferences.getMaxBudget() != null && preferences.getIdealBudget() != null &&
            preferences.getMaxBudget().compareTo(preferences.getIdealBudget()) < 0) {
            preferences.setMaxBudget(preferences.getIdealBudget());
        }
        
        if (preferences.getIdealBudget() != null && preferences.getMinBudget() != null &&
            preferences.getIdealBudget().compareTo(preferences.getMinBudget()) < 0) {
            preferences.setMinBudget(preferences.getIdealBudget());
        }
    }

    /**
     * Validate preferences for business rule compliance.
     */
    private void validatePreferences(UserPreferences preferences) {
        if (preferences.getUserId() == null || preferences.getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        
        // Validate optimization weights sum to reasonable range
        if (preferences.getBudgetImportance() != null && preferences.getActivityImportance() != null &&
            preferences.getWeatherImportance() != null && preferences.getConvenienceImportance() != null) {
            
            BigDecimal sum = preferences.getBudgetImportance()
                    .add(preferences.getActivityImportance())
                    .add(preferences.getWeatherImportance())
                    .add(preferences.getConvenienceImportance());
            
            if (sum.compareTo(BigDecimal.valueOf(4.0)) > 0) {
                log.warn("Optimization weights sum ({}) exceeds recommended maximum (4.0) for user: {}", 
                        sum, preferences.getUserId());
            }
        }
        
        // Validate activity lists don't conflict
        if (preferences.getPreferredActivities() != null && preferences.getAvoidedActivities() != null) {
            Set<String> preferred = new HashSet<>(preferences.getPreferredActivities());
            Set<String> avoided = new HashSet<>(preferences.getAvoidedActivities());
            
            preferred.retainAll(avoided);
            if (!preferred.isEmpty()) {
                log.warn("User {} has conflicting activity preferences: {}", 
                        preferences.getUserId(), preferred);
            }
        }
    }
}