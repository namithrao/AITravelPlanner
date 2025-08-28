package com.vacationoptimizer.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

/**
 * Firebase configuration for authentication and services.
 */
@Configuration
@Slf4j
public class FirebaseConfig {

    @Value("${spring.security.firebase.project-id}")
    private String firebaseProjectId;

    @Value("${spring.security.firebase.service-account-key:}")
    private String serviceAccountKey;

    @PostConstruct
    public void initializeFirebase() {
        try {
            // Check if Firebase is already initialized
            if (!FirebaseApp.getApps().isEmpty()) {
                log.info("Firebase already initialized");
                return;
            }

            FirebaseOptions.Builder optionsBuilder = FirebaseOptions.builder()
                    .setProjectId(firebaseProjectId);

            // Initialize with service account key if provided
            if (serviceAccountKey != null && !serviceAccountKey.isEmpty()) {
                try {
                    InputStream serviceAccount = null;
                    
                    if (serviceAccountKey.startsWith("classpath:")) {
                        // Load from classpath
                        String path = serviceAccountKey.substring("classpath:".length());
                        Resource resource = new ClassPathResource(path);
                        if (resource.exists()) {
                            serviceAccount = resource.getInputStream();
                            log.debug("Loading Firebase service account from classpath: {}", path);
                        } else {
                            log.warn("Firebase service account file not found on classpath: {}", path);
                        }
                    } else if (serviceAccountKey.startsWith("file:")) {
                        // Load from file system
                        String path = serviceAccountKey.substring("file:".length());
                        Resource resource = new FileSystemResource(path);
                        if (resource.exists()) {
                            serviceAccount = resource.getInputStream();
                            log.debug("Loading Firebase service account from file: {}", path);
                        } else {
                            log.warn("Firebase service account file not found: {}", path);
                        }
                    } else {
                        // Try to decode as base64 (for environment variable storage)
                        try {
                            byte[] decodedKey = Base64.getDecoder().decode(serviceAccountKey);
                            serviceAccount = new ByteArrayInputStream(decodedKey);
                            log.debug("Loading Firebase service account from base64 encoded string");
                        } catch (IllegalArgumentException e) {
                            log.warn("Failed to decode service account key as base64: {}", e.getMessage());
                        }
                    }
                    
                    if (serviceAccount != null) {
                        GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount);
                        optionsBuilder.setCredentials(credentials);
                        log.info("Firebase initialized with service account credentials");
                    } else {
                        throw new IOException("Could not load Firebase service account");
                    }
                } catch (Exception e) {
                    log.warn("Failed to load service account key, falling back to default credentials: {}", 
                            e.getMessage());
                    optionsBuilder.setCredentials(GoogleCredentials.getApplicationDefault());
                }
            } else {
                // Use default credentials (for local development or deployed environments)
                try {
                    optionsBuilder.setCredentials(GoogleCredentials.getApplicationDefault());
                    log.info("Firebase initialized with application default credentials");
                } catch (IOException e) {
                    log.warn("No Firebase credentials available, authentication will be disabled: {}", 
                            e.getMessage());
                    return;
                }
            }

            FirebaseApp.initializeApp(optionsBuilder.build());
            log.info("Firebase successfully initialized for project: {}", firebaseProjectId);

        } catch (Exception e) {
            log.error("Failed to initialize Firebase: {}", e.getMessage());
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }

    /**
     * Configuration for local development without Firebase credentials.
     */
    @Configuration
    @Profile("local")
    @Slf4j
    public static class LocalFirebaseConfig {

        @PostConstruct
        public void initializeLocalFirebase() {
            // For local development, we might not have Firebase credentials
            // The security filter will handle missing authentication gracefully
            log.info("Local development mode - Firebase authentication is optional");
        }
    }
}