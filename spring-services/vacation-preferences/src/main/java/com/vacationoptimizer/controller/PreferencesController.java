package com.vacationoptimizer.controller;

import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.service.PreferencesService;
import com.vacationoptimizer.dto.PreferencesRequest;
import com.vacationoptimizer.dto.PreferencesResponse;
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

/**
 * REST controller for managing personal vacation preferences.
 * Provides CRUD operations and preference analytics for vacation optimization.
 */
@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Preferences", description = "Personal vacation preferences management")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8000"}) // Allow web UI origins
public class PreferencesController {

    private final PreferencesService preferencesService;

    @Operation(summary = "Get user's vacation preferences", 
               description = "Retrieves personal vacation preferences and constraints for the specified user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Preferences retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "User preferences not found - returns default preferences"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access to user preferences")
    })
    @GetMapping("/{userId}")
    public ResponseEntity<PreferencesResponse> getUserPreferences(
            @Parameter(description = "Firebase User ID", required = true)
            @PathVariable String userId,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Getting preferences for user: {}", userId);
        
        // Validate user can access these preferences (same user or admin)
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized access attempt to preferences for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            UserPreferences preferences = preferencesService.getUserPreferences(userId);
            PreferencesResponse response = PreferencesResponse.fromEntity(preferences);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error retrieving preferences for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Update user's vacation preferences", 
               description = "Updates or creates personal vacation preferences and optimization weights")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Preferences updated successfully"),
        @ApiResponse(responseCode = "201", description = "Preferences created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid preference data"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PutMapping("/{userId}")
    public ResponseEntity<PreferencesResponse> updateUserPreferences(
            @Parameter(description = "Firebase User ID", required = true)
            @PathVariable String userId,
            @Valid @RequestBody PreferencesRequest request,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Updating preferences for user: {}", userId);
        
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized preference update attempt for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            UserPreferences preferences = request.toEntity(userId);
            UserPreferences saved = preferencesService.saveUserPreferences(preferences);
            PreferencesResponse response = PreferencesResponse.fromEntity(saved);
            
            // Return 201 for new preferences, 200 for updates
            HttpStatus status = saved.getVersion() == 1 ? HttpStatus.CREATED : HttpStatus.OK;
            return ResponseEntity.status(status).body(response);
        } catch (Exception e) {
            log.error("Error updating preferences for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Reset user preferences to defaults", 
               description = "Resets user's vacation preferences to system default values")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Preferences reset successfully"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/{userId}/reset")
    public ResponseEntity<PreferencesResponse> resetUserPreferences(
            @Parameter(description = "Firebase User ID", required = true)
            @PathVariable String userId,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Resetting preferences to defaults for user: {}", userId);
        
        if (!canAccessUserData(userId, principal)) {
            log.warn("Unauthorized preference reset attempt for user: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            UserPreferences defaults = preferencesService.resetToDefaults(userId);
            PreferencesResponse response = PreferencesResponse.fromEntity(defaults);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error resetting preferences for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Get preference analytics", 
               description = "Retrieves aggregated preference analytics for system optimization")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    @GetMapping("/analytics")
    public ResponseEntity<Object> getPreferenceAnalytics(@AuthenticationPrincipal Principal principal) {
        
        log.info("Getting preference analytics");
        
        // Only allow admin access to analytics
        if (!isAdmin(principal)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            Object analytics = preferencesService.getPreferenceAnalytics();
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            log.error("Error retrieving preference analytics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Get similar users", 
               description = "Find users with similar preferences for collaborative filtering")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Similar users found"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @GetMapping("/{userId}/similar")
    public ResponseEntity<List<String>> getSimilarUsers(
            @Parameter(description = "Firebase User ID", required = true)
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal Principal principal) {
        
        log.info("Finding similar users for: {}", userId);
        
        if (!canAccessUserData(userId, principal)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            List<String> similarUsers = preferencesService.findSimilarUsers(userId, limit);
            return ResponseEntity.ok(similarUsers);
        } catch (Exception e) {
            log.error("Error finding similar users for {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Health check for preferences service", 
               description = "Returns service health status for Lambda integration")
    @GetMapping("/health")
    public ResponseEntity<Object> healthCheck() {
        return ResponseEntity.ok(java.util.Map.of(
                "status", "UP",
                "service", "preferences",
                "timestamp", java.time.Instant.now()
        ));
    }

    // Helper methods for authorization
    private boolean canAccessUserData(String userId, Principal principal) {
        if (principal == null) return false;
        
        // User can access their own data
        if (userId.equals(principal.getName())) return true;
        
        // Check if user has admin role (implement based on your security setup)
        return isAdmin(principal);
    }
    
    private boolean isAdmin(Principal principal) {
        // Implement admin check based on your security configuration
        // For now, return false (implement based on Firebase custom claims or roles)
        return false;
    }
}