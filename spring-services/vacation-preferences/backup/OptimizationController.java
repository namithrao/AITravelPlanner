package com.vacationoptimizer.controller;

import com.vacationoptimizer.dto.VacationPlan;
import com.vacationoptimizer.dto.OptimizationResult;
import com.vacationoptimizer.dto.DestinationRecommendation;
import com.vacationoptimizer.service.VacationOptimizationService;
import com.vacationoptimizer.service.DestinationMatchingService;
import com.vacationoptimizer.dto.VacationValidationRequest;
import com.vacationoptimizer.dto.OptimizationRequest;
import com.vacationoptimizer.dto.DestinationMatchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * REST controller for vacation optimization and destination matching.
 * Provides AI-powered vacation planning, budget optimization, and personalized recommendations.
 */
@RestController
@RequestMapping("/api/vacation")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Vacation Optimization", description = "AI-powered vacation planning and optimization")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8000"}) // Allow web UI origins
public class OptimizationController {

    private final VacationOptimizationService optimizationService;
    private final DestinationMatchingService destinationMatchingService;

    @Operation(summary = "Validate vacation plan", 
               description = "Validates vacation plan against user preferences using multi-criteria analysis")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Validation completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid vacation plan data"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/validate")
    public ResponseEntity<OptimizationResult> validateVacationPlan(
            @Valid @RequestBody VacationValidationRequest request,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Validating vacation plan for user: {} to destination: {}", 
                request.getUserId(), request.getVacationPlan().getDestination());
        
        if (!canAccessUserData(request.getUserId(), principal)) {
            log.warn("Unauthorized vacation validation attempt for user: {}", request.getUserId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            OptimizationResult result = optimizationService.validateVacationPlan(
                    request.getUserId(), request.getVacationPlan());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error validating vacation plan for user {}: {}", request.getUserId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Optimize vacation budget", 
               description = "Optimizes vacation budget allocation and generates value enhancement suggestions")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Optimization completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid optimization request"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResult> optimizeVacationBudget(
            @Valid @RequestBody OptimizationRequest request,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Optimizing vacation budget for user: {} with budget: {}", 
                request.getUserId(), request.getMaxBudget());
        
        if (!canAccessUserData(request.getUserId(), principal)) {
            log.warn("Unauthorized budget optimization attempt for user: {}", request.getUserId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            // Create vacation plan from request
            VacationPlan plan = VacationPlan.builder()
                    .destination(request.getDestination())
                    .totalBudget(request.getMaxBudget())
                    .duration(request.getDuration())
                    .plannedActivities(request.getActivities())
                    .build();
            
            OptimizationResult result = optimizationService.optimizeVacationBudget(request.getUserId(), plan);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error optimizing vacation budget for user {}: {}", request.getUserId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Score vacation options", 
               description = "Scores multiple vacation options against user preferences")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Scoring completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid vacation options"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/score")
    public ResponseEntity<List<OptimizationResult>> scoreVacationOptions(
            @Parameter(description = "User ID", required = true)
            @RequestParam String userId,
            @Valid @RequestBody List<VacationPlan> vacationOptions,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Scoring {} vacation options for user: {}", vacationOptions.size(), userId);
        
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized vacation scoring attempt for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            List<OptimizationResult> results = vacationOptions.stream()
                    .map(plan -> optimizationService.validateVacationPlan(userId, plan))
                    .toList();
            
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error scoring vacation options for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Generate vacation alternatives", 
               description = "Generates alternative vacation options based on base plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Alternatives generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid base vacation plan"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/alternatives")
    public ResponseEntity<Map<String, List<VacationPlan>>> generateVacationAlternatives(
            @Parameter(description = "User ID", required = true)
            @RequestParam String userId,
            @Valid @RequestBody VacationPlan basePlan,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Generating vacation alternatives for user: {} based on: {}", userId, basePlan.getDestination());
        
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized alternative generation attempt for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            OptimizationResult result = optimizationService.optimizeVacationBudget(userId, basePlan);
            
            Map<String, List<VacationPlan>> alternatives = Map.of(
                    "alternatives", result.getAlternatives()
            );
            
            return ResponseEntity.ok(alternatives);
        } catch (Exception e) {
            log.error("Error generating alternatives for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Get destination recommendations", 
               description = "AI-powered destination recommendations based on user preferences")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recommendations generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/destinations/match")
    public ResponseEntity<Map<String, Object>> getDestinationRecommendations(
            @Valid @RequestBody DestinationMatchRequest request,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Getting destination recommendations for user: {} with budget: {}", 
                request.getUserId(), request.getBudget());
        
        if (!canAccessUserData(request.getUserId(), principal)) {
            log.warn("Unauthorized destination recommendation attempt for user: {}", request.getUserId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            List<DestinationRecommendation> recommendations = destinationMatchingService
                    .findMatchingDestinations(
                            request.getUserId(),
                            request.getBudget(),
                            request.getPreferredActivities(),
                            request.getTravelStyle(),
                            request.getSeason(),
                            request.getDuration()
                    );
            
            Map<String, List<DestinationRecommendation>> alternatives = 
                    destinationMatchingService.getAlternativeOptions(request.getUserId(), recommendations);
            
            Map<String, Object> response = Map.of(
                    "destinations", recommendations,
                    "budgetAlternatives", alternatives.get("budgetAlternatives"),
                    "luxuryOptions", alternatives.get("luxuryOptions"),
                    "generatedAt", java.time.Instant.now(),
                    "totalRecommendations", recommendations.size()
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting destination recommendations for user {}: {}", request.getUserId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Get popular destinations", 
               description = "Returns popular destinations based on aggregate user preferences")
    @GetMapping("/destinations/popular")
    public ResponseEntity<List<DestinationRecommendation>> getPopularDestinations(
            @RequestParam(defaultValue = "10") int limit) {
        
        log.info("Getting popular destinations (limit: {})", limit);
        
        try {
            // For demo purposes, return a subset of destinations
            // In production, this would be based on actual user data and booking patterns
            List<DestinationRecommendation> popular = destinationMatchingService
                    .findMatchingDestinations("demo-user", null, null, "comfort", null, 7)
                    .stream()
                    .limit(limit)
                    .toList();
            
            return ResponseEntity.ok(popular);
        } catch (Exception e) {
            log.error("Error getting popular destinations: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Get seasonal recommendations", 
               description = "Returns destination recommendations optimized for specific seasons")
    @PostMapping("/destinations/seasonal")
    public ResponseEntity<List<DestinationRecommendation>> getSeasonalRecommendations(
            @Parameter(description = "User ID", required = true)
            @RequestParam String userId,
            @Parameter(description = "Season (spring, summer, fall, winter)", required = true)
            @RequestParam String season,
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Getting seasonal recommendations for user: {} in season: {}", userId, season);
        
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized seasonal recommendation attempt for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            List<DestinationRecommendation> recommendations = destinationMatchingService
                    .findMatchingDestinations(userId, null, null, null, season, null)
                    .stream()
                    .limit(limit)
                    .toList();
            
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            log.error("Error getting seasonal recommendations for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Health check for optimization service", 
               description = "Returns optimization service health status for Lambda integration")
    @GetMapping("/health")
    public ResponseEntity<Object> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "vacation-optimization",
                "algorithms", List.of("MCDA", "collaborative-filtering", "budget-optimization"),
                "timestamp", java.time.Instant.now()
        ));
    }

    // Helper method for authorization
    private boolean canAccessUserData(String userId, Principal principal) {
        if (principal == null) return false;
        return userId.equals(principal.getName()) || isAdmin(principal);
    }
    
    private boolean isAdmin(Principal principal) {
        // Implement admin check based on your security configuration
        return false;
    }
}