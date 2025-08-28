# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Personal Vacation Optimizer - an enterprise-grade vacation planning system built with Spring Boot 3 microservices and AWS Lambda functions. The system helps users plan personalized vacations using multi-criteria decision analysis (MCDA) algorithms, AI-powered recommendations, and comprehensive budget optimization.

## Technology Stack

### Backend Services
- **Spring Boot 3.3** with Java 17 (microservices)
- **AWS Lambda** with Node.js 22.x (serverless functions)
- **PostgreSQL** (Render-hosted database)
- **Firebase Authentication** (JWT-based auth)

### Frontend & Tools
- **Gradio** (Python web UI)
- **Amazon Bedrock** (Claude Haiku 3.5)
- **MCP (Model Context Protocol)** for AI tool integration
- **OpenTelemetry** for distributed tracing

### Infrastructure
- **AWS** (Lambda, API Gateway, CloudWatch)
- **Render.com** (Spring Boot hosting)
- **Terraform** (Infrastructure as Code)
- **GitHub Actions** (CI/CD)

## Required Services & Setup

Before starting development, you need to set up these services:

### 1. Firebase Authentication
```bash
# Create project at https://console.firebase.google.com/
# Enable Authentication with Email/Password
# Download service account key to:
# spring-services/vacation-preferences/src/main/resources/firebase-service-account.json
```

### 2. AWS Account (Free Tier)
```bash
# Configure AWS CLI
aws configure
# Need: AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY
# Region: us-east-1 (for Bedrock access)
# Ensure Bedrock model access: claude-3-5-haiku-20241022-v1:0
```

### 3. Render Account (Free Tier)
```bash
# Sign up at https://render.com/
# Connect GitHub repository
# Set up PostgreSQL database (free tier)
# Configure web service for Spring Boot deployment
```

### 4. GitHub Repository
```bash
# Set repository secrets:
# AWS_ACCESS_KEY_ID=your-aws-access-key
# AWS_SECRET_ACCESS_KEY=your-aws-secret-key
# RENDER_PRODUCTION_DEPLOY_HOOK=https://api.render.com/deploy/srv-xxx
```

## Development Commands

### Initial Setup
```bash
# Clone repository and install dependencies
git clone <repository-url>
cd AITravelAgent

# Install Lambda dependencies
(cd lambdas/agent-authorizer && npm install)
(cd lambdas/mcp-authorizer && npm install)
(cd lambdas/bookings-mcp && npm install)

# Set up Spring Boot service
cd spring-services/vacation-preferences
./gradlew build
./gradlew test  # Run tests with Testcontainers

# Set up Firebase authentication
cd web && ./pre-web.sh

# Create Python virtual environment for web UI
cd web
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

### Local Development
```bash
# Start Spring Boot service (with PostgreSQL)
cd spring-services/vacation-preferences
./gradlew bootRun
# Available at: http://localhost:8080
# Health check: http://localhost:8080/actuator/health
# API docs: http://localhost:8080/swagger-ui.html

# Start Lambda functions locally (optional - requires SAM CLI)
sam local start-api --port 3001

# Start web UI
cd web
source .venv/bin/activate
python app.py
# Access at: http://localhost:8000/login-page
```

### Testing
```bash
# Spring Boot tests (includes Testcontainers integration tests)
cd spring-services/vacation-preferences
./gradlew test
./gradlew integrationTest

# Lambda function tests
cd lambdas/bookings-mcp
npm test

# End-to-end testing
docker-compose -f docker-compose.test.yml up --abort-on-container-exit

# Security and dependency checks
./gradlew dependencyCheckAnalyze
npm audit
```

### Deployment
```bash
# Deploy AWS infrastructure (Lambda functions, API Gateway)
cd terraform
terraform init
terraform plan -var-file="environments/prod.tfvars"
terraform apply

# Spring Boot service deploys automatically via GitHub Actions
# Manual deployment:
gh workflow run spring-boot-ci.yml

# Check deployment status
curl -f https://vacation-preferences.onrender.com/actuator/health
```

### Cleanup
```bash
# Destroy AWS resources
cd terraform
terraform destroy

# Render services can be deleted from dashboard
```

## Architecture Overview

The system uses a hybrid microservices architecture optimized for free-tier deployment:

### Service Architecture
```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│    Web UI       │    │   AWS Lambda     │    │   Spring Boot       │
│   (Gradio)      │◄──►│     (MCP)        │◄──►│   (Microservice)    │
│   Port 8000     │    │   Node.js 22     │    │     Java 17         │
└─────────────────┘    └──────────────────┘    └─────────────────────┘
        │                        │                         │
        ▼                        ▼                         ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│   Firebase      │    │   API Gateway    │    │   PostgreSQL        │
│     Auth        │    │   (Serverless)   │    │   (Render)          │
└─────────────────┘    └──────────────────┘    └─────────────────────┘
```

### Core Components

1. **Spring Boot Microservice** (`spring-services/vacation-preferences/`):
   - **Purpose**: Advanced vacation optimization using MCDA algorithms
   - **Technology**: Spring Boot 3.3, Java 17, PostgreSQL, Testcontainers
   - **Features**: Multi-criteria scoring, collaborative filtering, budget optimization
   - **Deployment**: Render.com free tier with Docker containerization

2. **AWS Lambda Functions** (`lambdas/`):
   - **MCP Server** (`bookings-mcp/`): Model Context Protocol server for AI tools
   - **Authorizers** (`agent-authorizer/`, `mcp-authorizer/`): JWT token validation
   - **Technology**: Node.js 22.x, arm64 architecture for cost efficiency

3. **Web UI** (`web/`):
   - **Purpose**: Interactive vacation planning interface
   - **Technology**: Python Gradio, Firebase Authentication
   - **Features**: User registration, preference management, vacation optimization

4. **Infrastructure** (`terraform/`):
   - **AWS**: Lambda functions, API Gateway, CloudWatch, IAM roles
   - **Deployment**: Terraform with arm64 Lambda architecture
   - **Monitoring**: CloudWatch logs and metrics

## Key Design Patterns

### Authentication Flow
```
User → Firebase Auth → JWT Token → Lambda Authorizer → Spring Boot Service
```

### Optimization Algorithm
- **Multi-Criteria Decision Analysis (MCDA)** with weighted scoring
- **Collaborative Filtering** for destination recommendations
- **Budget Optimization** using constraint satisfaction
- **Activity Matching** with semantic similarity

### Observability
- **Correlation IDs** for distributed tracing across all services
- **Structured Logging** with JSON format and consistent fields
- **Custom Metrics** using Micrometer and Prometheus format
- **Health Checks** for all service endpoints

## Important Files & Directories

### Spring Boot Service (`spring-services/vacation-preferences/`)
- **Core Logic**: `src/main/java/com/vacationoptimizer/`
  - `service/VacationOptimizationService.java`: MCDA optimization algorithms
  - `controller/PreferencesController.java`: REST API endpoints
  - `config/ObservabilityConfig.java`: Metrics and tracing setup
- **Configuration**: `application.yml`, `Dockerfile`, `render.yaml`
- **Tests**: `src/test/java/` (JUnit 5, Testcontainers, integration tests)

### Lambda Functions (`lambdas/`)
- **MCP Tools**: `bookings-mcp/tool-*.js` (vacation planning tools)
- **Authorizers**: JWT token validation for API Gateway
- **Configuration**: `package.json`, deployment scripts

### Infrastructure (`terraform/`)
- **main.tf**: AWS resources (Lambda, API Gateway, IAM)
- **environments/**: Environment-specific configurations
- **modules/**: Reusable Terraform modules

### CI/CD (`.github/workflows/`)
- **spring-boot-ci.yml**: Spring Boot testing, building, deployment
- **lambda-ci.yml**: Lambda function deployment
- **pr-validation.yml**: Code quality and security checks

## Available Tools & APIs

### MCP Server Tools (`lambdas/bookings-mcp/`)
- `get-user-preferences`: Retrieve user vacation preferences
- `validate-vacation-plan`: Score and validate vacation plans
- `optimize-vacation-budget`: Budget-constrained optimization
- `get-destination-recommendations`: AI-powered suggestions
- `book-car`: Car rental booking
- `book-hotel`: Hotel reservation booking

### Spring Boot REST API
```bash
# User preferences
GET    /api/preferences/{userId}
PUT    /api/preferences/{userId}

# Vacation optimization
POST   /api/vacation/optimize
POST   /api/vacation/score

# Destination matching
POST   /api/destinations/match

# Monitoring
GET    /actuator/health
GET    /actuator/metrics
GET    /actuator/prometheus
```

### Authentication Context
All services use Firebase JWT authentication with user context:
- **User ID**: Extracted from JWT claims
- **Correlation IDs**: Tracked across service boundaries
- **Authorization**: Role-based access control (future)

## Development Guidelines

### Code Quality
- **Java**: Follow Spring Boot best practices, use Lombok for boilerplate
- **JavaScript**: ES2022 features, async/await patterns
- **Testing**: Comprehensive unit and integration tests
- **Security**: No hardcoded secrets, proper input validation

### Performance
- **Caching**: Intelligent caching to minimize database calls
- **Async Processing**: Non-blocking operations where possible
- **Resource Management**: Connection pooling, proper cleanup
- **Free Tier Optimization**: Efficient resource usage

### Monitoring
- **Logs**: Structured JSON logging with correlation IDs
- **Metrics**: Custom business metrics and system health
- **Tracing**: OpenTelemetry for distributed request tracing
- **Alerts**: Proactive monitoring of critical paths

## Environment Configuration

### Required Environment Variables
```bash
# Firebase Configuration
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_SERVICE_ACCOUNT_KEY=base64-encoded-service-account-json

# Spring Boot Service
SPRING_BOOT_SERVICE_URL=https://vacation-preferences.onrender.com
DATABASE_URL=postgresql://user:pass@host:port/db
JWT_SIGNATURE_SECRET=your-jwt-secret

# AWS Configuration
AWS_ACCESS_KEY_ID=your-aws-access-key
AWS_SECRET_ACCESS_KEY=your-aws-secret-key
AWS_REGION=us-east-1

# Bedrock Model Access
BEDROCK_MODEL_ID=us.anthropic.claude-3-5-haiku-20241022-v1:0
```

### Local Development
- **Database**: PostgreSQL via Docker or local installation
- **Authentication**: Firebase emulator or real Firebase project
- **AWS**: LocalStack for Lambda testing (optional)
- **Monitoring**: Local Prometheus/Grafana setup (optional)

## Troubleshooting

### Common Issues
1. **Firebase Token Validation**: Ensure service account key is properly configured
2. **Database Connection**: Check PostgreSQL credentials and network access
3. **Lambda Cold Starts**: arm64 architecture reduces costs but may have longer starts
4. **CORS Issues**: Verify API Gateway CORS configuration

### Debugging Tools
```bash
# Check Spring Boot health
curl http://localhost:8080/actuator/health

# View application logs
docker logs vacation-preferences

# Test Lambda functions
aws lambda invoke --function-name bookings-mcp-server test-output.json

# Monitor metrics
curl http://localhost:8080/actuator/prometheus
```