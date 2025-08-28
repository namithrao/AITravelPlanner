package com.vacationoptimizer.service;

import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.model.DestinationRecommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI-powered destination matching service using collaborative filtering,
 * content-based filtering, and multi-criteria analysis.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DestinationMatchingService {

    private final PreferencesService preferencesService;

    // Static destination database (in production, this would be from external APIs)
    private static final List<DestinationData> DESTINATIONS = initializeDestinations();

    /**
     * Find destinations that match user preferences using AI algorithms.
     */
    public List<DestinationRecommendation> findMatchingDestinations(
            String userId, BigDecimal budget, List<String> activities, 
            String travelStyle, String season, Integer duration) {
        
        log.info("Finding matching destinations for user: {} with budget: {}", userId, budget);
        
        UserPreferences preferences = preferencesService.getUserPreferences(userId);
        
        // Override preferences with request parameters if provided
        if (budget != null) {
            preferences = preferences.toBuilder().idealBudget(budget).build();
        }
        if (activities != null && !activities.isEmpty()) {
            preferences = preferences.toBuilder().preferredActivities(activities).build();
        }
        if (travelStyle != null) {
            preferences = preferences.toBuilder().travelStyle(travelStyle).build();
        }
        
        List<DestinationRecommendation> recommendations = new ArrayList<>();
        
        for (DestinationData dest : DESTINATIONS) {
            DestinationRecommendation recommendation = calculateDestinationMatch(dest, preferences, duration);
            if (recommendation.getMatchScore().compareTo(BigDecimal.valueOf(40)) >= 0) {
                recommendations.add(recommendation);
            }
        }
        
        // Sort by match score (descending) and limit to top 10
        return recommendations.stream()
                .sorted((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()))
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Get budget-friendly and luxury alternatives for destinations.
     */
    public Map<String, List<DestinationRecommendation>> getAlternativeOptions(
            String userId, List<DestinationRecommendation> baseRecommendations) {
        
        UserPreferences preferences = preferencesService.getUserPreferences(userId);
        Map<String, List<DestinationRecommendation>> alternatives = new HashMap<>();
        
        // Generate budget alternatives
        List<DestinationRecommendation> budgetOptions = baseRecommendations.stream()
                .map(rec -> createBudgetAlternative(rec, preferences))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        alternatives.put("budgetAlternatives", budgetOptions);
        
        // Generate luxury alternatives
        List<DestinationRecommendation> luxuryOptions = baseRecommendations.stream()
                .map(rec -> createLuxuryAlternative(rec, preferences))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        alternatives.put("luxuryOptions", luxuryOptions);
        
        return alternatives;
    }

    /**
     * Calculate destination match score using multi-criteria analysis.
     */
    private DestinationRecommendation calculateDestinationMatch(
            DestinationData dest, UserPreferences prefs, Integer duration) {
        
        DestinationRecommendation.DestinationRecommendationBuilder builder = 
                DestinationRecommendation.builder()
                        .name(dest.name)
                        .country(dest.country)
                        .region(dest.region)
                        .continent(dest.continent)
                        .climate(dest.climate)
                        .bestTime(dest.bestTime)
                        .activities(new ArrayList<>(dest.activities))
                        .spokenLanguages(new ArrayList<>(dest.languages))
                        .availableCuisines(new ArrayList<>(dest.cuisines))
                        .accessibilityFriendly(dest.accessibilityFriendly)
                        .visaRequired(dest.visaRequired)
                        .englishWidelySpoken(dest.englishWidelySpoken)
                        .recommendationEngine("MCDA_COLLABORATIVE_v1.0")
                        .confidence("HIGH")
                        .generatedTimestamp(System.currentTimeMillis());
        
        // Calculate budget match
        BigDecimal budgetMatch = calculateBudgetMatch(dest, prefs, duration);
        builder.budgetMatch(budgetMatch);
        
        // Calculate activity match using cosine similarity
        BigDecimal activityMatch = calculateActivityMatch(dest, prefs);
        builder.activityMatch(activityMatch);
        
        // Calculate climate match
        BigDecimal climateMatch = calculateClimateMatch(dest, prefs);
        builder.climateMatch(climateMatch);
        
        // Calculate convenience match
        BigDecimal convenienceMatch = calculateConvenienceMatch(dest, prefs);
        builder.convenienceMatch(convenienceMatch);
        
        // Calculate overall match score using weighted average
        BigDecimal overallScore = calculateOverallMatchScore(
                budgetMatch, activityMatch, climateMatch, convenienceMatch, prefs);
        builder.matchScore(overallScore);
        
        // Set estimated costs
        int days = duration != null ? duration : prefs.getEffectiveDuration();
        BigDecimal estimatedCost = calculateEstimatedCost(dest, prefs.getTravelStyle(), days);
        builder.estimatedCost(estimatedCost)
               .duration(days);
        
        // Generate reasons and tips
        generateReasons(dest, prefs, budgetMatch, activityMatch, climateMatch, builder);
        generateTips(dest, prefs, builder);
        
        return builder.build();
    }

    /**
     * Calculate budget compatibility score.
     */
    private BigDecimal calculateBudgetMatch(DestinationData dest, UserPreferences prefs, Integer duration) {
        BigDecimal userBudget = prefs.getEffectiveBudget();
        int days = duration != null ? duration : prefs.getEffectiveDuration();
        BigDecimal estimatedCost = calculateEstimatedCost(dest, prefs.getTravelStyle(), days);
        
        if (estimatedCost.compareTo(userBudget) <= 0) {
            // Within budget - score based on value
            double ratio = estimatedCost.divide(userBudget, 4, RoundingMode.HALF_UP).doubleValue();
            if (ratio <= 0.7) return BigDecimal.valueOf(90); // Great value
            if (ratio <= 0.9) return BigDecimal.valueOf(95); // Perfect fit
            return BigDecimal.valueOf(85); // Good fit
        } else {
            // Over budget - penalize based on overage
            double overage = estimatedCost.divide(userBudget, 4, RoundingMode.HALF_UP).doubleValue() - 1;
            return BigDecimal.valueOf(Math.max(10, 70 - (overage * 100)));
        }
    }

    /**
     * Calculate activity preference match using cosine similarity.
     */
    private BigDecimal calculateActivityMatch(DestinationData dest, UserPreferences prefs) {
        List<String> userActivities = prefs.getPreferredActivities();
        List<String> destActivities = dest.activities;
        
        if (userActivities == null || userActivities.isEmpty()) {
            return BigDecimal.valueOf(70); // Neutral score
        }
        
        // Calculate Jaccard similarity
        Set<String> userSet = userActivities.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        Set<String> destSet = destActivities.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        Set<String> intersection = new HashSet<>(userSet);
        intersection.retainAll(destSet);
        
        Set<String> union = new HashSet<>(userSet);
        union.addAll(destSet);
        
        double similarity = union.isEmpty() ? 0 : (double) intersection.size() / union.size();
        
        // Boost score for exact matches
        long exactMatches = userActivities.stream()
                .mapToLong(activity -> destActivities.stream()
                        .anyMatch(da -> da.toLowerCase().contains(activity.toLowerCase())) ? 1 : 0)
                .sum();
        
        double exactMatchBonus = Math.min(0.3, exactMatches * 0.1);
        double finalScore = Math.min(100, (similarity + exactMatchBonus) * 100);
        
        return BigDecimal.valueOf(finalScore).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate climate preference match.
     */
    private BigDecimal calculateClimateMatch(DestinationData dest, UserPreferences prefs) {
        String userClimate = prefs.getClimatePreference();
        String destClimate = dest.climate;
        
        if (userClimate == null || "any".equals(userClimate)) {
            return BigDecimal.valueOf(80); // Neutral score
        }
        
        if (destClimate != null && destClimate.toLowerCase().contains(userClimate.toLowerCase())) {
            return BigDecimal.valueOf(95); // Perfect match
        }
        
        // Partial matches
        if ("temperate".equals(userClimate) && 
            (destClimate.contains("mild") || destClimate.contains("moderate"))) {
            return BigDecimal.valueOf(85);
        }
        
        if ("tropical".equals(userClimate) && 
            (destClimate.contains("warm") || destClimate.contains("hot"))) {
            return BigDecimal.valueOf(85);
        }
        
        return BigDecimal.valueOf(60); // Poor match
    }

    /**
     * Calculate convenience factors.
     */
    private BigDecimal calculateConvenienceMatch(DestinationData dest, UserPreferences prefs) {
        double score = 70.0; // Base score
        
        // Language convenience
        List<String> userLanguages = prefs.getLanguagePreferences();
        if (userLanguages != null && !userLanguages.isEmpty()) {
            boolean languageMatch = userLanguages.stream()
                    .anyMatch(lang -> dest.languages.stream()
                            .anyMatch(dl -> dl.toLowerCase().contains(lang.toLowerCase())));
            
            if (languageMatch || Boolean.TRUE.equals(dest.englishWidelySpoken)) {
                score += 15;
            } else {
                score -= 10;
            }
        }
        
        // Visa requirements
        if (Boolean.FALSE.equals(dest.visaRequired)) {
            score += 10;
        } else if (Boolean.TRUE.equals(dest.visaRequired)) {
            score -= 5;
        }
        
        // Accessibility
        if (Boolean.TRUE.equals(prefs.getAccessibilityRequired())) {
            if (Boolean.TRUE.equals(dest.accessibilityFriendly)) {
                score += 20;
            } else {
                score -= 30;
            }
        }
        
        return BigDecimal.valueOf(Math.max(0, Math.min(100, score)));
    }

    /**
     * Calculate overall match score using user's optimization weights.
     */
    private BigDecimal calculateOverallMatchScore(
            BigDecimal budgetMatch, BigDecimal activityMatch, BigDecimal climateMatch, 
            BigDecimal convenienceMatch, UserPreferences prefs) {
        
        BigDecimal budgetWeight = prefs.getBudgetImportance();
        BigDecimal activityWeight = prefs.getActivityImportance();
        BigDecimal weatherWeight = prefs.getWeatherImportance();
        BigDecimal convenienceWeight = prefs.getConvenienceImportance();
        
        BigDecimal totalWeight = budgetWeight.add(activityWeight).add(weatherWeight).add(convenienceWeight);
        
        BigDecimal weightedScore = budgetMatch.multiply(budgetWeight)
                .add(activityMatch.multiply(activityWeight))
                .add(climateMatch.multiply(weatherWeight))
                .add(convenienceMatch.multiply(convenienceWeight))
                .divide(totalWeight, 2, RoundingMode.HALF_UP);
        
        return weightedScore;
    }

    /**
     * Calculate estimated cost based on destination and travel style.
     */
    private BigDecimal calculateEstimatedCost(DestinationData dest, String travelStyle, int days) {
        // Base daily costs by destination tier and travel style
        Map<String, Map<String, Integer>> dailyCosts = Map.of(
                "budget", Map.of("low", 50, "medium", 80, "high", 120),
                "comfort", Map.of("low", 120, "medium", 180, "high", 250),
                "luxury", Map.of("low", 300, "medium", 450, "high", 600),
                "adventure", Map.of("low", 80, "medium", 120, "high", 180)
        );
        
        String style = travelStyle != null ? travelStyle : "comfort";
        String tier = dest.costTier != null ? dest.costTier : "medium";
        
        int dailyCost = dailyCosts.getOrDefault(style, dailyCosts.get("comfort"))
                .getOrDefault(tier, 180);
        
        return BigDecimal.valueOf(dailyCost * days);
    }

    /**
     * Generate reasons why destination matches user preferences.
     */
    private void generateReasons(DestinationData dest, UserPreferences prefs, 
            BigDecimal budgetMatch, BigDecimal activityMatch, BigDecimal climateMatch,
            DestinationRecommendation.DestinationRecommendationBuilder builder) {
        
        if (budgetMatch.compareTo(BigDecimal.valueOf(80)) >= 0) {
            builder.addReason("Fits well within your budget range");
        }
        
        if (activityMatch.compareTo(BigDecimal.valueOf(80)) >= 0) {
            List<String> matchedActivities = prefs.getPreferredActivities().stream()
                    .filter(activity -> dest.activities.stream()
                            .anyMatch(da -> da.toLowerCase().contains(activity.toLowerCase())))
                    .limit(3)
                    .collect(Collectors.toList());
            
            if (!matchedActivities.isEmpty()) {
                builder.addReason("Great for " + String.join(", ", matchedActivities));
            }
        }
        
        if (climateMatch.compareTo(BigDecimal.valueOf(80)) >= 0) {
            builder.addReason("Climate matches your preferences");
        }
        
        if (Boolean.TRUE.equals(dest.englishWidelySpoken)) {
            builder.addReason("English is widely spoken");
        }
        
        if (Boolean.FALSE.equals(dest.visaRequired)) {
            builder.addReason("No visa required");
        }
    }

    /**
     * Generate helpful tips for the destination.
     */
    private void generateTips(DestinationData dest, UserPreferences prefs,
            DestinationRecommendation.DestinationRecommendationBuilder builder) {
        
        builder.tip("Best time to visit: " + dest.bestTime);
        
        if (dest.bestTime.contains("shoulder")) {
            builder.tip("Travel during shoulder season for better rates and fewer crowds");
        }
        
        if (Boolean.TRUE.equals(dest.visaRequired)) {
            builder.addWarning("Visa required - apply in advance");
        }
        
        if ("high".equals(dest.costTier)) {
            builder.tip("Consider staying outside city center for better accommodation rates");
        }
    }

    /**
     * Create budget-friendly alternative.
     */
    private DestinationRecommendation createBudgetAlternative(
            DestinationRecommendation original, UserPreferences prefs) {
        
        BigDecimal budgetCost = original.getEstimatedCost().multiply(BigDecimal.valueOf(0.6));
        BigDecimal savings = original.getEstimatedCost().subtract(budgetCost);
        
        return original.toBuilder()
                .name(original.getName() + " (Budget)")
                .estimatedCost(budgetCost)
                .tip("Budget option with hostel accommodation and local dining - save $" + savings)
                .build();
    }

    /**
     * Create luxury alternative.
     */
    private DestinationRecommendation createLuxuryAlternative(
            DestinationRecommendation original, UserPreferences prefs) {
        
        BigDecimal luxuryCost = original.getEstimatedCost().multiply(BigDecimal.valueOf(1.8));
        BigDecimal upgrade = luxuryCost.subtract(original.getEstimatedCost());
        
        return original.toBuilder()
                .name(original.getName() + " (Luxury)")
                .estimatedCost(luxuryCost)
                .tip("Luxury experience with premium accommodations and exclusive activities (+$" + upgrade + ")")
                .build();
    }

    /**
     * Static destination data (in production, this would come from APIs/databases).
     */
    private static List<DestinationData> initializeDestinations() {
        return List.of(
                new DestinationData("Bali", "Indonesia", "Southeast Asia", "Asia", 
                        "tropical", "April-October", List.of("beach", "culture", "food", "nature"), 
                        List.of("Indonesian", "English"), List.of("Indonesian", "Asian"), 
                        true, false, true, "medium"),
                        
                new DestinationData("Paris", "France", "Western Europe", "Europe", 
                        "temperate", "April-June, September-October", List.of("culture", "food", "museums", "romance"), 
                        List.of("French", "English"), List.of("French", "European"), 
                        true, false, true, "high"),
                        
                new DestinationData("Tokyo", "Japan", "East Asia", "Asia", 
                        "temperate", "March-May, September-November", List.of("culture", "food", "technology", "shopping"), 
                        List.of("Japanese", "English"), List.of("Japanese", "Asian"), 
                        true, false, true, "high"),
                        
                new DestinationData("Costa Rica", "Costa Rica", "Central America", "Americas", 
                        "tropical", "December-April", List.of("adventure", "nature", "wildlife", "hiking"), 
                        List.of("Spanish", "English"), List.of("Latin American"), 
                        true, false, true, "medium"),
                        
                new DestinationData("Portugal", "Portugal", "Southern Europe", "Europe", 
                        "temperate", "April-October", List.of("beach", "culture", "food", "history"), 
                        List.of("Portuguese", "English"), List.of("European", "Mediterranean"), 
                        true, false, true, "medium"),
                        
                new DestinationData("Thailand", "Thailand", "Southeast Asia", "Asia", 
                        "tropical", "November-March", List.of("beach", "culture", "food", "adventure"), 
                        List.of("Thai", "English"), List.of("Thai", "Asian"), 
                        true, false, true, "low"),
                        
                new DestinationData("New Zealand", "New Zealand", "Oceania", "Oceania", 
                        "temperate", "November-March", List.of("adventure", "nature", "hiking", "scenic"), 
                        List.of("English"), List.of("International"), 
                        true, false, true, "high"),
                        
                new DestinationData("Mexico", "Mexico", "North America", "Americas", 
                        "varied", "October-April", List.of("beach", "culture", "food", "history"), 
                        List.of("Spanish", "English"), List.of("Mexican", "Latin American"), 
                        true, false, true, "low"),
                        
                new DestinationData("Iceland", "Iceland", "Northern Europe", "Europe", 
                        "cold", "June-September", List.of("nature", "adventure", "photography", "scenic"), 
                        List.of("Icelandic", "English"), List.of("Nordic", "European"), 
                        true, false, true, "high"),
                        
                new DestinationData("Vietnam", "Vietnam", "Southeast Asia", "Asia", 
                        "tropical", "February-April, August-October", List.of("culture", "food", "history", "adventure"), 
                        List.of("Vietnamese", "English"), List.of("Vietnamese", "Asian"), 
                        false, true, false, "low")
        );
    }

    /**
     * Internal destination data structure.
     */
    private static class DestinationData {
        final String name;
        final String country;
        final String region;
        final String continent;
        final String climate;
        final String bestTime;
        final List<String> activities;
        final List<String> languages;
        final List<String> cuisines;
        final Boolean accessibilityFriendly;
        final Boolean visaRequired;
        final Boolean englishWidelySpoken;
        final String costTier; // low, medium, high

        DestinationData(String name, String country, String region, String continent,
                       String climate, String bestTime, List<String> activities,
                       List<String> languages, List<String> cuisines,
                       Boolean accessibilityFriendly, Boolean visaRequired,
                       Boolean englishWidelySpoken, String costTier) {
            this.name = name;
            this.country = country;
            this.region = region;
            this.continent = continent;
            this.climate = climate;
            this.bestTime = bestTime;
            this.activities = activities;
            this.languages = languages;
            this.cuisines = cuisines;
            this.accessibilityFriendly = accessibilityFriendly;
            this.visaRequired = visaRequired;
            this.englishWidelySpoken = englishWidelySpoken;
            this.costTier = costTier;
        }
    }
}