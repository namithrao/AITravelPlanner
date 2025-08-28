package com.vacationoptimizer.controller;

import com.vacationoptimizer.BaseIntegrationTest;
import com.vacationoptimizer.model.UserPreferences;
import com.vacationoptimizer.repository.UserPreferencesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PreferencesControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    private UserPreferences testPreferences;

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
    }

    @Test
    @DisplayName("Should get user preferences successfully")
    void shouldGetUserPreferencesSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);

        // When & Then
        mockMvc.perform(get("/api/preferences/{userId}", getTestUserId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(getTestUserId())))
                .andExpect(jsonPath("$.maxBudget", is(5000)))
                .andExpect(jsonPath("$.preferredActivities", hasSize(3)))
                .andExpect(jsonPath("$.preferredActivities", containsInAnyOrder("hiking", "museums", "beaches")))
                .andExpect(jsonPath("$.budgetImportance", is(0.8)))
                .andExpect(jsonPath("$.activityImportance", is(0.7)));
    }

    @Test
    @DisplayName("Should return 404 when user preferences not found")
    void shouldReturn404WhenUserPreferencesNotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/preferences/{userId}", "non-existent-user")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("User preferences not found")));
    }

    @Test
    @DisplayName("Should create user preferences successfully")
    void shouldCreateUserPreferencesSuccessfully() throws Exception {
        // Given
        String requestBody = asJson(testPreferences);

        // When
        ResultActions result = mockMvc.perform(post("/api/preferences")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId", is(getTestUserId())))
                .andExpect(jsonPath("$.maxBudget", is(5000)));

        // Then - Verify in database
        assertThat(userPreferencesRepository.existsById(getTestUserId())).isTrue();
        UserPreferences saved = userPreferencesRepository.findById(getTestUserId()).orElse(null);
        assertThat(saved).isNotNull();
        assertThat(saved.getMaxBudget()).isEqualTo(BigDecimal.valueOf(5000));
    }

    @Test
    @DisplayName("Should update user preferences successfully")
    void shouldUpdateUserPreferencesSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        
        UserPreferences updatedPreferences = testPreferences.toBuilder()
                .maxBudget(BigDecimal.valueOf(7000))
                .preferredActivities(Arrays.asList("skiing", "wine-tasting"))
                .build();
        
        String requestBody = asJson(updatedPreferences);

        // When
        mockMvc.perform(put("/api/preferences/{userId}", getTestUserId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxBudget", is(7000)))
                .andExpect(jsonPath("$.preferredActivities", hasSize(2)))
                .andExpect(jsonPath("$.preferredActivities", containsInAnyOrder("skiing", "wine-tasting")));

        // Then - Verify in database
        UserPreferences saved = userPreferencesRepository.findById(getTestUserId()).orElse(null);
        assertThat(saved).isNotNull();
        assertThat(saved.getMaxBudget()).isEqualTo(BigDecimal.valueOf(7000));
        assertThat(saved.getPreferredActivities()).containsExactly("skiing", "wine-tasting");
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent user preferences")
    void shouldReturn404WhenUpdatingNonExistentUserPreferences() throws Exception {
        // Given
        String requestBody = asJson(testPreferences);

        // When & Then
        mockMvc.perform(put("/api/preferences/{userId}", "non-existent-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("User preferences not found")));
    }

    @Test
    @DisplayName("Should delete user preferences successfully")
    void shouldDeleteUserPreferencesSuccessfully() throws Exception {
        // Given
        userPreferencesRepository.save(testPreferences);
        assertThat(userPreferencesRepository.existsById(getTestUserId())).isTrue();

        // When
        mockMvc.perform(delete("/api/preferences/{userId}", getTestUserId()))
                .andExpect(status().isNoContent());

        // Then - Verify deletion
        assertThat(userPreferencesRepository.existsById(getTestUserId())).isFalse();
    }

    @Test
    @DisplayName("Should validate request body with invalid budget")
    void shouldValidateRequestBodyWithInvalidBudget() throws Exception {
        // Given
        UserPreferences invalidPreferences = testPreferences.toBuilder()
                .maxBudget(BigDecimal.valueOf(50))  // Below minimum
                .build();
        
        String requestBody = asJson(invalidPreferences);

        // When & Then
        mockMvc.perform(post("/api/preferences")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }

    @Test
    @DisplayName("Should validate request body with invalid importance weights")
    void shouldValidateRequestBodyWithInvalidImportanceWeights() throws Exception {
        // Given
        UserPreferences invalidPreferences = testPreferences.toBuilder()
                .budgetImportance(BigDecimal.valueOf(1.5))  // Above maximum
                .build();
        
        String requestBody = asJson(invalidPreferences);

        // When & Then
        mockMvc.perform(post("/api/preferences")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }

    @Test
    @DisplayName("Should handle malformed JSON gracefully")
    void shouldHandleMalformedJsonGracefully() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/preferences")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Invalid JSON")));
    }

    @Test
    @DisplayName("Should handle missing required fields")
    void shouldHandleMissingRequiredFields() throws Exception {
        // Given - Missing userId
        String incompleteJson = "{\"maxBudget\": 5000}";

        // When & Then
        mockMvc.perform(post("/api/preferences")
                .contentType(MediaType.APPLICATION_JSON)
                .content(incompleteJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }
}