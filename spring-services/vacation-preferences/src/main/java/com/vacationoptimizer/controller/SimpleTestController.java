package com.vacationoptimizer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class SimpleTestController {
    
    @GetMapping("/test")
    public Map<String, Object> test() {
        return Map.of(
            "status", "success", 
            "message", "Personal Vacation Optimizer is working with Java " + System.getProperty("java.version"),
            "timestamp", System.currentTimeMillis()
        );
    }
    
    @GetMapping("/version")
    public Map<String, Object> version() {
        return Map.of(
            "java_version", System.getProperty("java.version"),
            "java_vendor", System.getProperty("java.vendor"),
            "spring_boot", "3.2.0",
            "service", "vacation-preferences",
            "status", "operational"
        );
    }
}