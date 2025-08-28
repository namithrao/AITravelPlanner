package com.vacationoptimizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Personal Vacation Optimizer Spring Boot Application
 * 
 * This application provides intelligent vacation planning and optimization services
 * including personal preference management, budget optimization, and AI-powered
 * destination recommendations.
 * 
 * Features:
 * - Personal vacation preferences management
 * - Multi-criteria vacation optimization algorithms  
 * - Budget analysis and optimization
 * - AI-powered destination matching
 * - Integration with AWS Lambda functions via REST APIs
 * - Firebase authentication support
 * - Comprehensive observability and monitoring
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@ConfigurationPropertiesScan
public class VacationPreferencesApplication {

    public static void main(String[] args) {
        SpringApplication.run(VacationPreferencesApplication.class, args);
    }
}