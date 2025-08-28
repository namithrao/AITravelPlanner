package com.vacationoptimizer.repository;

import com.vacationoptimizer.model.UserPreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserPreferences entity with custom query methods
 * for vacation optimization and analytics.
 */
@Repository
public interface UserPreferencesRepository extends JpaRepository<UserPreferences, String> {
    
    /**
     * Find users with similar budget ranges for collaborative filtering recommendations.
     */
    @Query("SELECT up FROM UserPreferences up WHERE " +
           "up.maxBudget BETWEEN :minBudget AND :maxBudget AND " +
           "up.userId != :excludeUserId")
    List<UserPreferences> findUsersWithSimilarBudget(
            @Param("minBudget") BigDecimal minBudget,
            @Param("maxBudget") BigDecimal maxBudget,
            @Param("excludeUserId") String excludeUserId);
    
    /**
     * Find users with similar activity preferences for recommendation algorithms.
     */
    @Query("SELECT DISTINCT up FROM UserPreferences up " +
           "JOIN up.preferredActivities pa " +
           "WHERE pa IN :activities AND up.userId != :excludeUserId")
    List<UserPreferences> findUsersWithSimilarActivities(
            @Param("activities") List<String> activities,
            @Param("excludeUserId") String excludeUserId);
    
    /**
     * Find users with similar travel style for collaborative filtering.
     */
    List<UserPreferences> findByTravelStyleAndUserIdNot(String travelStyle, String excludeUserId);
    
    /**
     * Find users requiring accessibility features.
     */
    List<UserPreferences> findByAccessibilityRequiredTrue();
    
    /**
     * Find users with specific climate preferences.
     */
    List<UserPreferences> findByClimatePreference(String climatePreference);
    
    /**
     * Find users with budget above a certain threshold for premium recommendations.
     */
    @Query("SELECT up FROM UserPreferences up WHERE up.maxBudget >= :threshold")
    List<UserPreferences> findUsersWithBudgetAbove(@Param("threshold") BigDecimal threshold);
    
    /**
     * Find users with specific dietary restrictions for cuisine recommendations.
     */
    @Query("SELECT DISTINCT up FROM UserPreferences up " +
           "JOIN up.dietaryRestrictions dr " +
           "WHERE dr IN :restrictions")
    List<UserPreferences> findUsersWithDietaryRestrictions(@Param("restrictions") List<String> restrictions);
    
    /**
     * Get optimization weight statistics for calibrating algorithms.
     */
    @Query("SELECT AVG(up.budgetImportance), AVG(up.activityImportance), " +
           "AVG(up.weatherImportance), AVG(up.convenienceImportance) " +
           "FROM UserPreferences up")
    Object[] getAverageOptimizationWeights();
    
    /**
     * Count users by travel style for analytics.
     */
    @Query("SELECT up.travelStyle, COUNT(up) FROM UserPreferences up " +
           "GROUP BY up.travelStyle")
    List<Object[]> countUsersByTravelStyle();
    
    /**
     * Find recently updated preferences for cache invalidation.
     */
    @Query("SELECT up FROM UserPreferences up WHERE up.updatedAt >= :since")
    List<UserPreferences> findRecentlyUpdated(@Param("since") java.time.LocalDateTime since);
    
    /**
     * Check if user exists (for quick existence checks).
     */
    boolean existsByUserId(String userId);
    
    /**
     * Find user preferences with default values populated if not exists.
     */
    @Query("SELECT up FROM UserPreferences up WHERE up.userId = :userId")
    Optional<UserPreferences> findByUserIdWithDefaults(@Param("userId") String userId);
}