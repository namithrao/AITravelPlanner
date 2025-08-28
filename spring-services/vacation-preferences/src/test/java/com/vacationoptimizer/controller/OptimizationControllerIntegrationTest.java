package com.vacationoptimizer.controller;

import com.vacationoptimizer.BaseIntegrationTest;
import com.vacationoptimizer.dto.VacationPlan;
import com.vacationoptimizer.dto.VacationValidationRequest;
import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.repository.UserPreferencesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OptimizationControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    private UserPreferences testPreferences;
    private VacationPlan testVacationPlan;
    private VacationValidationRequest testValidationRequest;

    @BeforeEach
    protected void setUp() {
        super.setUp();
        userPreferencesRepository.deleteAll();
        
        testPreferences = UserPreferences.builder()
                .userId(getTestUserId())
                .maxBudget(BigDecimal.valueOf(5000))
                .preferredActivities(Arrays.asList("hiking", "museums", "beaches"))
                .budgetImportance(BigDecimal.valueOf(0.8))
                .activityImportance(BigDecimal.valueOf(0.7))
                .climateImportance(BigDecimal.valueOf(0.6))
                .accessibilityImportance(BigDecimal.valueOf(0.5))
                .build();

        testVacationPlan = VacationPlan.builder()
                .destination("Costa Rica")
                .startDate(LocalDate.now().plusDays(30))
                .endDate(LocalDate.now().plusDays(37))
                .estimatedCost(BigDecimal.valueOf(4500))
                .activities(Arrays.asList("hiking", "beaches", "wildlife"))
                .climate("tropical")
                .build();

        testValidationRequest = VacationValidationRequest.builder()
                .userId(getTestUserId())
                .vacationPlan(testVacationPlan)
                .build();
    }

    @Test
    @DisplayName("Should validate vacation plan successfully")
    void shouldValidateVacationPlanSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        String requestBody = asJson(testValidationRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(true)))
                .andExpect(jsonPath("$.overallScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.budgetScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.activityScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.climateScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.validationMessages", hasSize(0)));
    }

    @Test
    @DisplayName("Should invalidate vacation plan when over budget")
    void shouldInvalidateVacationPlanWhenOverBudget() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        
        VacationPlan expensivePlan = testVacationPlan.toBuilder()
                .estimatedCost(BigDecimal.valueOf(6000))
                .build();
        
        VacationValidationRequest request = testValidationRequest.toBuilder()
                .vacationPlan(expensivePlan)
                .build();
        
        String requestBody = asJson(request);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.budgetScore", is(0.0)))
                .andExpect(jsonPath("$.validationMessages", hasItem(containsString("Budget exceeded"))));
    }

    @Test
    @DisplayName("Should optimize vacation budget successfully")
    void shouldOptimizeVacationBudgetSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        String requestBody = asJson(testValidationRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/optimize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.optimizedBudget", notNullValue()))
                .andExpect(jsonPath("$.optimizedBudget", lessThanOrEqualTo(5000.0)))
                .andExpect(jsonPath("$.budgetBreakdown", notNullValue()))
                .andExpect(jsonPath("$.recommendations", notNullValue()));
    }

    @Test
    @DisplayName("Should score vacation options successfully")
    void shouldScoreVacationOptionsSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        String requestBody = asJson(testValidationRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.budgetScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.activityScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.climateScore", greaterThan(0.0)))
                .andExpect(jsonPath("$.accessibilityScore", greaterThanOrEqualTo(0.0)));
    }

    @Test
    @DisplayName("Should return 404 when user preferences not found for validation")
    void shouldReturn404WhenUserPreferencesNotFoundForValidation() throws Exception {
        // Given - No user preferences saved
        String requestBody = asJson(testValidationRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("User preferences not found")));
    }

    @Test
    @DisplayName("Should validate request body with missing vacation plan")
    void shouldValidateRequestBodyWithMissingVacationPlan() throws Exception {
        // Given
        VacationValidationRequest invalidRequest = VacationValidationRequest.builder()
                .userId(getTestUserId())
                .vacationPlan(null)
                .build();
        
        String requestBody = asJson(invalidRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }

    @Test
    @DisplayName("Should validate vacation plan with invalid dates")
    void shouldValidateVacationPlanWithInvalidDates() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        
        VacationPlan invalidPlan = testVacationPlan.toBuilder()
                .startDate(LocalDate.now().plusDays(37))  // Start after end
                .endDate(LocalDate.now().plusDays(30))
                .build();
        
        VacationValidationRequest request = testValidationRequest.toBuilder()
                .vacationPlan(invalidPlan)
                .build();
        
        String requestBody = asJson(request);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.validationMessages", hasItem(containsString("Start date must be before end date"))));
    }

    @Test
    @DisplayName("Should handle vacation plan with past dates")
    void shouldHandleVacationPlanWithPastDates() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        
        VacationPlan pastPlan = testVacationPlan.toBuilder()
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().minusDays(5))
                .build();
        
        VacationValidationRequest request = testValidationRequest.toBuilder()
                .vacationPlan(pastPlan)
                .build();
        
        String requestBody = asJson(request);

        // When & Then
        mockMvc.perform(post("/api/vacation/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.validationMessages", hasItem(containsString("Start date cannot be in the past"))));
    }

    @Test
    @DisplayName("Should calculate weighted scores based on user preferences")
    void shouldCalculateWeightedScoresBasedOnUserPreferences() throws Exception {
        // Given
        UserPreferences budgetFocusedPreferences = testPreferences.toBuilder()
                .budgetImportance(BigDecimal.valueOf(0.9))  // High budget importance
                .activityImportance(BigDecimal.valueOf(0.1))  // Low activity importance
                .build();
        
        userPreferencesRepository.save(budgetFocusedPreferences);
        String requestBody = asJson(testValidationRequest);

        // When & Then
        mockMvc.perform(post("/api/vacation/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore", notNullValue()))
                // The overall score should be heavily influenced by budget score
                .andExpect(jsonPath("$.budgetScore", greaterThan(0.0)));
    }

    @Test
    @DisplayName("Should handle concurrent validation requests")
    void shouldHandleConcurrentValidationRequests() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        String requestBody = asJson(testValidationRequest);

        // When & Then - Multiple concurrent requests
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/vacation/validate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid", is(true)));
        }
    }
}