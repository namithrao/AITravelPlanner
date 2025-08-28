package com.vacationoptimizer.config;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
@EnableWebSecurity
@Profile("test")
public class TestSecurityConfiguration {

    @Bean
    @Primary
    public FirebaseAuth mockFirebaseAuth() throws Exception {
        FirebaseAuth firebaseAuth = mock(FirebaseAuth.class);
        FirebaseToken firebaseToken = mock(FirebaseToken.class);
        
        when(firebaseToken.getUid()).thenReturn("test-user-123");
        when(firebaseToken.getName()).thenReturn("Test User");
        when(firebaseToken.getEmail()).thenReturn("test@example.com");
        
        when(firebaseAuth.verifyIdToken(anyString())).thenReturn(firebaseToken);
        
        return firebaseAuth;
    }

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/actuator/**").permitAll()
                        .anyRequest().permitAll())
                .build();
    }
}