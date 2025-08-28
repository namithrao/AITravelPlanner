# Quick Local Testing Guide

Follow these simple steps to run and test the Personal Vacation Optimizer locally.

## Prerequisites

Make sure you have installed:
- Java 17 (check with `java --version`)
- Python 3.11+ (check with `python3 --version`)

**That's it!** No Docker or Firebase setup needed for basic testing.

## Step 1: Start Spring Boot Service (uses in-memory H2 database)

The project is already configured for easy local testing with an in-memory database.

```bash
cd spring-services/vacation-preferences

# Start the service with local profile (uses in-memory H2 database)
./gradlew bootRun --args='--spring.profiles.active=local'
```

The service will start at `http://localhost:8080` with:
- In-memory H2 database (no setup required)
- Sample test data pre-loaded
- H2 console available at `http://localhost:8080/h2-console`

## Step 2: Test the API

Open a new terminal and test the endpoints:

```bash
# Test health endpoint
curl http://localhost:8080/actuator/health

# View H2 database console (optional)
# Go to http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:vacation_optimizer
# Username: sa
# Password: (leave empty)

# Test vacation optimization with sample data
curl -X POST http://localhost:8080/api/vacation/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "test-user",
    "destination": "Bali",
    "estimatedCost": 2000,
    "activities": ["beach", "culture"],
    "climate": "tropical",
    "duration": 7
  }'

# Test user preferences (creates if doesn't exist)
curl -X PUT http://localhost:8080/api/preferences/test-user \
  -H "Content-Type: application/json" \
  -d '{
    "maxBudget": 3000,
    "preferredActivities": ["beach", "adventure", "culture"],
    "climatePreference": "tropical",
    "budgetImportance": 0.3,
    "activityImportance": 0.3,
    "climateImportance": 0.25,
    "accessibilityImportance": 0.15
  }'

# Get user preferences
curl http://localhost:8080/api/preferences/test-user
```

## Step 3: Set Up Web UI (Optional)

If you want to test the web interface:

```bash
cd web

# Create virtual environment
python3 -m venv .venv
source .venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Start the web UI
python app.py
```

Access the web UI at `http://localhost:8000/login-page`

## Testing the Optimization Algorithms

Try these test scenarios to see the optimization in action:

```bash
# Scenario 1: Budget-conscious traveler
curl -X POST http://localhost:8080/api/vacation/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "budget-traveler",
    "destination": "Thailand",
    "estimatedCost": 1500,
    "activities": ["beach", "culture"],
    "climate": "tropical",
    "duration": 10
  }'

# Scenario 2: Luxury traveler
curl -X POST http://localhost:8080/api/vacation/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "luxury-traveler", 
    "destination": "Maldives",
    "estimatedCost": 8000,
    "activities": ["beach", "relaxation"],
    "climate": "tropical",
    "duration": 7
  }'

# Scenario 3: Adventure seeker
curl -X POST http://localhost:8080/api/vacation/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "adventure-seeker",
    "destination": "New Zealand", 
    "estimatedCost": 4000,
    "activities": ["hiking", "adventure", "nature"],
    "climate": "temperate",
    "duration": 14
  }'
```

## What You Should See

1. **Health Check**: Should return `{"status":"UP"}`
2. **Optimization Results**: JSON response with scores for budget, activities, climate, and overall optimization score
3. **User Preferences**: Ability to save and retrieve user vacation preferences
4. **H2 Console**: Database interface showing tables and data

## Troubleshooting

### If Spring Boot won't start:
```bash
# Make sure you're using Java 17
java --version

# Check for port conflicts
lsof -i :8080

# View detailed logs
./gradlew bootRun --debug --args='--spring.profiles.active=local'
```

### If API calls fail:
```bash
# Check if service is running
curl http://localhost:8080/actuator/health

# Test with verbose output
curl -v http://localhost:8080/api/preferences/test-user
```

## Quick Start (One Command)

```bash
# Start Spring Boot service
cd spring-services/vacation-preferences && ./gradlew bootRun --args='--spring.profiles.active=local'
```

## Stopping the Service

- Press `Ctrl+C` in the terminal running Spring Boot
- The H2 database will automatically shut down (data is not persisted)