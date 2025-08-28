package com.vacationoptimizer.config;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Spring Security configuration with Firebase JWT authentication.
 */
@Configuration
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/h2-console/**").permitAll() // For local development
                .requestMatchers("/api/vacation/destinations/popular").permitAll() // Public destination data
                
                // Protected endpoints - require authentication
                .requestMatchers("/api/preferences/**").authenticated()
                .requestMatchers("/api/vacation/**").authenticated()
                .requestMatchers("/actuator/**").authenticated()
                
                .anyRequest().authenticated()
            )
            .addFilterBefore(firebaseAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        // Allow H2 console frames in development
        http.headers(headers -> headers.frameOptions().sameOrigin());

        return http.build();
    }

    @Bean
    public FirebaseAuthenticationFilter firebaseAuthenticationFilter() {
        return new FirebaseAuthenticationFilter();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow specific origins (configured via application properties)
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "https://*.onrender.com",
                "https://*.firebaseapp.com",
                "https://*.web.app"
        ));
        
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    /**
     * Firebase JWT authentication filter.
     */
    @Slf4j
    public static class FirebaseAuthenticationFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                FilterChain filterChain) throws ServletException, IOException {
            
            try {
                String authToken = extractAuthToken(request);
                
                if (authToken != null) {
                    FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(authToken);
                    String userId = decodedToken.getUid();
                    String email = decodedToken.getEmail();
                    
                    log.debug("Authenticated Firebase user: {} ({})", userId, email);
                    
                    // Create Spring Security authentication
                    FirebaseAuthenticationToken authentication = new FirebaseAuthenticationToken(
                            userId, email, decodedToken, getAuthorities(decodedToken)
                    );
                    
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (FirebaseAuthException e) {
                log.warn("Firebase token verification failed: {}", e.getMessage());
                // Continue without authentication - let Spring Security handle authorization
            } catch (Exception e) {
                log.error("Error during Firebase authentication: {}", e.getMessage());
            }
            
            filterChain.doFilter(request, response);
        }

        private String extractAuthToken(HttpServletRequest request) {
            String bearerToken = request.getHeader("Authorization");
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
            return null;
        }

        private Collection<SimpleGrantedAuthority> getAuthorities(FirebaseToken token) {
            // Extract custom claims for roles if available
            Object adminClaim = token.getClaims().get("admin");
            if (Boolean.TRUE.equals(adminClaim)) {
                return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER"));
            }
            
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            String path = request.getRequestURI();
            
            // Skip filter for public endpoints
            return path.startsWith("/actuator/health") ||
                   path.startsWith("/actuator/info") ||
                   path.startsWith("/swagger-ui") ||
                   path.startsWith("/api-docs") ||
                   path.startsWith("/h2-console") ||
                   path.equals("/api/vacation/destinations/popular");
        }
    }

    /**
     * Custom authentication token for Firebase users.
     */
    public static class FirebaseAuthenticationToken extends AbstractAuthenticationToken {
        private final String userId;
        private final String email;
        private final FirebaseToken firebaseToken;

        public FirebaseAuthenticationToken(String userId, String email, FirebaseToken firebaseToken,
                Collection<SimpleGrantedAuthority> authorities) {
            super(authorities);
            this.userId = userId;
            this.email = email;
            this.firebaseToken = firebaseToken;
            setAuthenticated(true);
        }

        @Override
        public Object getCredentials() {
            return firebaseToken;
        }

        @Override
        public Object getPrincipal() {
            return userId;
        }

        @Override
        public String getName() {
            return userId;
        }

        public String getEmail() {
            return email;
        }

        public FirebaseToken getFirebaseToken() {
            return firebaseToken;
        }
    }
}