package com.vacationoptimizer.repository;

import com.vacationoptimizer.BaseIntegrationTest;
import com.vacationoptimizer.model.UserPreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class UserPreferencesRepositoryTest extends BaseIntegrationTest {

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    @Autowired
    private TestEntityManager entityManager;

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
    @DisplayName("Should save and retrieve user preferences successfully")
    void shouldSaveAndRetrieveUserPreferencesSuccessfully() {
        // When
        UserPreferences saved = userPreferencesRepository.save(testPreferences);
        entityManager.flush();
        entityManager.clear();

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getUserId()).isEqualTo(getTestUserId());

        Optional<UserPreferences> retrieved = userPreferencesRepository.findById(getTestUserId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getMaxBudget()).isEqualTo(BigDecimal.valueOf(5000));
        assertThat(retrieved.get().getPreferredActivities()).containsExactly("hiking", "museums", "beaches");
    }

    @Test
    @DisplayName("Should update existing user preferences")
    void shouldUpdateExistingUserPreferences() {
        // Given
        userPreferencesRepository.save(testPreferences);
        entityManager.flush();
        entityManager.clear();

        // When
        UserPreferences updated = testPreferences.toBuilder()
                .maxBudget(BigDecimal.valueOf(7000))
                .preferredActivities(Arrays.asList("skiing", "wine-tasting"))
                .build();
        
        UserPreferences saved = userPreferencesRepository.save(updated);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<UserPreferences> retrieved = userPreferencesRepository.findById(getTestUserId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getMaxBudget()).isEqualTo(BigDecimal.valueOf(7000));
        assertThat(retrieved.get().getPreferredActivities()).containsExactly("skiing", "wine-tasting");
    }

    @Test
    @DisplayName("Should delete user preferences successfully")
    void shouldDeleteUserPreferencesSuccessfully() {
        // Given
        userPreferencesRepository.save(testPreferences);
        assertThat(userPreferencesRepository.existsById(getTestUserId())).isTrue();

        // When
        userPreferencesRepository.deleteById(getTestUserId());
        entityManager.flush();

        // Then
        assertThat(userPreferencesRepository.existsById(getTestUserId())).isFalse();
    }

    @Test
    @DisplayName("Should enforce unique user ID constraint")
    void shouldEnforceUniqueUserIdConstraint() {
        // Given
        userPreferencesRepository.save(testPreferences);
        entityManager.flush();

        // When & Then
        UserPreferences duplicate = UserPreferences.builder()
                .userId(getTestUserId())  // Same user ID
                .maxBudget(BigDecimal.valueOf(3000))
                .build();

        // This should update, not create duplicate
        UserPreferences result = userPreferencesRepository.save(duplicate);
        entityManager.flush();

        List<UserPreferences> all = userPreferencesRepository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getMaxBudget()).isEqualTo(BigDecimal.valueOf(3000));
    }

    @Test
    @DisplayName("Should handle null values appropriately")
    void shouldHandleNullValuesAppropriately() {
        // Given
        UserPreferences preferencesWithNulls = UserPreferences.builder()
                .userId(getTestUserId())
                .maxBudget(BigDecimal.valueOf(1000))
                .preferredActivities(null)  // Null list
                .build();

        // When
        UserPreferences saved = userPreferencesRepository.save(preferencesWithNulls);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<UserPreferences> retrieved = userPreferencesRepository.findById(getTestUserId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getPreferredActivities()).isNull();
    }

    @Test
    @DisplayName("Should validate budget constraints")
    void shouldValidateBudgetConstraints() {
        // Given
        UserPreferences invalidBudget = testPreferences.toBuilder()
                .maxBudget(null)  // Null budget should be rejected
                .build();

        // When & Then
        assertThatThrownBy(() -> {
            userPreferencesRepository.save(invalidBudget);
            entityManager.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Should handle large preference lists")
    void shouldHandleLargePreferenceLists() {
        // Given
        List<String> manyActivities = Arrays.asList(
                "hiking", "museums", "beaches", "skiing", "diving", "climbing",
                "kayaking", "cycling", "photography", "wine-tasting", "cooking",
                "shopping", "nightlife", "festivals", "wildlife", "architecture"
        );
        
        UserPreferences preferencesWithManyActivities = testPreferences.toBuilder()
                .preferredActivities(manyActivities)
                .build();

        // When
        UserPreferences saved = userPreferencesRepository.save(preferencesWithManyActivities);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<UserPreferences> retrieved = userPreferencesRepository.findById(getTestUserId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getPreferredActivities()).hasSize(16);
        assertThat(retrieved.get().getPreferredActivities()).containsAll(manyActivities);
    }

    @Test
    @DisplayName("Should persist and retrieve decimal precision correctly")
    void shouldPersistAndRetrieveDecimalPrecisionCorrectly() {
        // Given
        UserPreferences precisePreferences = testPreferences.toBuilder()
                .maxBudget(new BigDecimal("4999.99"))
                .budgetImportance(new BigDecimal("0.123456"))
                .build();

        // When
        userPreferencesRepository.save(precisePreferences);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<UserPreferences> retrieved = userPreferencesRepository.findById(getTestUserId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getMaxBudget()).isEqualTo(new BigDecimal("4999.99"));
        assertThat(retrieved.get().getBudgetImportance()).isEqualTo(new BigDecimal("0.123456"));
    }

    @Test
    @DisplayName("Should maintain data integrity across transactions")
    void shouldMaintainDataIntegrityAcrossTransactions() {
        // Given
        userPreferencesRepository.save(testPreferences);
        entityManager.flush();

        // When - Simulate concurrent access
        Optional<UserPreferences> first = userPreferencesRepository.findById(getTestUserId());
        Optional<UserPreferences> second = userPreferencesRepository.findById(getTestUserId());

        // Then
        assertThat(first).isPresent();
        assertThat(second).isPresent();
        assertThat(first.get().getMaxBudget()).isEqualTo(second.get().getMaxBudget());
        assertThat(first.get().getPreferredActivities()).isEqualTo(second.get().getPreferredActivities());
    }
}