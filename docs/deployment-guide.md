# Personal Vacation Optimizer - Deployment Guide

This guide covers the complete deployment of the Personal Vacation Optimizer system, including all microservices, infrastructure, and monitoring components.

## 🏗️ Architecture Overview

The system consists of four main components:
- **Spring Boot Service**: Vacation preferences and optimization (deployed on Render)
- **AWS Lambda Functions**: AI agent and MCP server (deployed on AWS)
- **Web UI**: Gradio-based frontend with Firebase auth (deployable anywhere)
- **Infrastructure**: Terraform-managed AWS resources

## 📋 Prerequisites

### Required Accounts:
- [ ] **GitHub**: Repository hosting and CI/CD
- [ ] **AWS**: Lambda functions and infrastructure
- [ ] **Render**: Spring Boot service hosting
- [ ] **Firebase**: Authentication service

### Required Tools:
```bash
# Development tools
git clone https://github.com/your-username/personal-vacation-optimizer.git
cd personal-vacation-optimizer

# AWS CLI
aws --version  # Verify AWS CLI is installed and configured

# Terraform
terraform --version  # Version 1.6.0 or later

# Node.js and Python
node --version  # Version 22.x for Lambda functions
python --version  # Version 3.11 for web UI

# Java
java --version  # Version 17 for Spring Boot
```

## 🔧 Configuration Setup

### 1. Firebase Configuration

Create a Firebase project and configure authentication:

```bash
# Set up Firebase project
# 1. Go to https://console.firebase.google.com/
# 2. Create a new project: "personal-vacation-optimizer"
# 3. Enable Authentication with Email/Password
# 4. Generate service account key

# Download service account key to:
# spring-services/vacation-preferences/src/main/resources/firebase-service-account.json
```

### 2. Environment Variables

Create environment configuration files:

```bash
# .env.local (for local development)
cat > .env.local << EOF
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_SERVICE_ACCOUNT_KEY=path/to/service-account.json
SPRING_BOOT_SERVICE_URL=http://localhost:8080
DATABASE_URL=postgresql://username:password@localhost:5432/vacation_optimizer
JWT_SIGNATURE_SECRET=your-jwt-secret
EOF

# .env.production (for production deployment)
cat > .env.production << EOF
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_SERVICE_ACCOUNT_KEY=/path/to/service-account.json
SPRING_BOOT_SERVICE_URL=https://vacation-preferences.onrender.com
DATABASE_URL=your-render-postgres-url
JWT_SIGNATURE_SECRET=your-production-jwt-secret
EOF
```

### 3. GitHub Secrets

Configure the following secrets in your GitHub repository:

```bash
# Repository Settings > Secrets and Variables > Actions

# AWS Configuration
AWS_ACCESS_KEY_ID=your-aws-access-key
AWS_SECRET_ACCESS_KEY=your-aws-secret-key

# Render Deployment Hooks
RENDER_PRODUCTION_DEPLOY_HOOK=https://api.render.com/deploy/srv-xxx
RENDER_STAGING_DEPLOY_HOOK=https://api.render.com/deploy/srv-yyy

# GitHub Container Registry (automatically available)
GITHUB_TOKEN=automatically-provided
```

## 🚀 Deployment Steps

### Phase 1: Infrastructure Deployment

Deploy AWS infrastructure using Terraform:

```bash
# 1. Initialize Terraform
cd terraform
terraform init

# 2. Plan infrastructure changes
terraform plan -var-file="environments/prod.tfvars" -out=tfplan

# 3. Apply infrastructure
terraform apply tfplan

# 4. Save outputs for later use
terraform output -json > ../terraform-outputs.json
```

### Phase 2: Spring Boot Service Deployment

Deploy the Spring Boot service to Render:

```bash
# 1. Connect to Render
# Go to https://dashboard.render.com/
# Connect your GitHub repository

# 2. Create Web Service
# - Name: vacation-preferences
# - Environment: Docker
# - Build Command: (automatic from Dockerfile)
# - Start Command: (automatic from Dockerfile)
# - Plan: Free

# 3. Configure Environment Variables in Render Dashboard:
SPRING_PROFILES_ACTIVE=production
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_SERVICE_ACCOUNT_KEY=your-base64-encoded-service-account-json
DATABASE_URL=automatically-provided-by-render
PORT=8080
JAVA_OPTS=-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0

# 4. Deploy
# Render will automatically deploy when you push to main branch
```

### Phase 3: Lambda Functions Deployment

Lambda functions are automatically deployed via GitHub Actions when pushing to main branch. Manual deployment:

```bash
# Ensure AWS credentials are configured
aws configure list

# Deploy infrastructure (includes Lambda functions)
cd terraform
terraform apply

# Verify deployment
aws lambda list-functions --query 'Functions[?contains(FunctionName, `vacation`) || contains(FunctionName, `mcp`)].[FunctionName,Runtime,LastModified]' --output table
```

### Phase 4: Web UI Deployment

Deploy the web UI (example using Render Static Site):

```bash
# 1. Configure web UI for production
cd web
cp .env.example .env.production

# Edit .env.production with your Firebase config
cat > .env.production << EOF
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_API_KEY=your-firebase-web-api-key
FIREBASE_AUTH_DOMAIN=your-project.firebaseapp.com
FIREBASE_APP_ID=your-firebase-app-id
MCP_ENDPOINT=your-mcp-api-gateway-url
AGENT_ENDPOINT=your-agent-api-gateway-url
EOF

# 2. Create Render Static Site
# - Connect repository
# - Build Command: cd web && pip install -r requirements.txt
# - Publish Directory: web
# - Add environment variables from .env.production
```

## 🔍 Verification and Testing

### 1. Health Checks

Verify all services are running:

```bash
# Spring Boot Service
curl -f https://vacation-preferences.onrender.com/actuator/health

# Lambda Functions (get URLs from Terraform outputs)
MCP_ENDPOINT=$(cat terraform-outputs.json | jq -r '.outputs_map.value.mcp_endpoint')
AGENT_ENDPOINT=$(cat terraform-outputs.json | jq -r '.outputs_map.value.agent_endpoint')

curl -f "$MCP_ENDPOINT/health"
curl -f "$AGENT_ENDPOINT/health"

# Database Connection (from Spring Boot)
curl -f https://vacation-preferences.onrender.com/actuator/health/db
```

### 2. Integration Testing

Test the complete flow:

```bash
# 1. Web UI Authentication
# Visit your web UI URL and test Firebase login

# 2. API Integration
# Use the web UI to:
# - Set vacation preferences
# - Request destination recommendations
# - Validate a vacation plan
# - Optimize vacation budget

# 3. Monitoring
# Check logs in Render Dashboard
# View Lambda logs in AWS CloudWatch
# Monitor metrics in Spring Boot Actuator endpoints
```

### 3. Performance Testing

Basic performance validation:

```bash
# Test Spring Boot service response times
curl -w "@curl-format.txt" -o /dev/null -s https://vacation-preferences.onrender.com/actuator/health

# Create curl-format.txt:
cat > curl-format.txt << EOF
     time_namelookup:  %{time_namelookup}\n
        time_connect:  %{time_connect}\n
     time_appconnect:  %{time_appconnect}\n
    time_pretransfer:  %{time_pretransfer}\n
       time_redirect:  %{time_redirect}\n
  time_starttransfer:  %{time_starttransfer}\n
                     ----------\n
          time_total:  %{time_total}\n
EOF
```

## 📊 Monitoring Setup

### 1. Application Monitoring

Monitor key metrics:

```bash
# Spring Boot Actuator Endpoints
curl https://vacation-preferences.onrender.com/actuator/metrics
curl https://vacation-preferences.onrender.com/actuator/prometheus

# Custom application metrics
curl https://vacation-preferences.onrender.com/actuator/metrics/vacation.optimization.score
curl https://vacation-preferences.onrender.com/actuator/metrics/service.method.duration
```

### 2. Log Analysis

Access logs for debugging:

```bash
# Render Logs (via dashboard or CLI)
render logs -s vacation-preferences

# AWS Lambda Logs
aws logs describe-log-groups --log-group-name-prefix /aws/lambda/

# Filter logs by correlation ID
aws logs filter-log-events --log-group-name /aws/lambda/bookings-mcp-server \
  --filter-pattern "correlation-id-here"
```

### 3. Alerting Configuration

Set up basic alerting:

```bash
# Render Alerts (configure in dashboard):
# - Service down alerts
# - High memory usage
# - Deployment failure notifications

# AWS CloudWatch Alarms (via Terraform):
# - Lambda error rates
# - API Gateway 5xx errors
# - Lambda duration thresholds
```

## 🔄 CI/CD Pipeline

The GitHub Actions workflows handle automated deployment:

### Triggered Workflows:

1. **Pull Request Validation** (`pr-validation.yml`):
   - Code quality checks
   - Security scanning
   - Documentation validation

2. **Spring Boot CI/CD** (`spring-boot-ci.yml`):
   - Automated testing with Testcontainers
   - Docker image building
   - Render deployment

3. **Lambda CI/CD** (`lambda-ci.yml`):
   - Lambda function testing
   - Terraform validation
   - AWS deployment

4. **Release Pipeline** (`release.yml`):
   - Version tagging
   - Multi-service deployment
   - GitHub release creation

### Manual Deployment:

```bash
# Force deployment without code changes
gh workflow run spring-boot-ci.yml
gh workflow run lambda-ci.yml

# Create a new release
gh workflow run release.yml -f version=v1.1.0
```

## 🛠️ Troubleshooting

### Common Issues:

#### Spring Boot Service:
```bash
# Memory issues on Render free tier
# Check memory usage
curl https://vacation-preferences.onrender.com/actuator/metrics/jvm.memory.used

# Database connection issues
curl https://vacation-preferences.onrender.com/actuator/health/db

# Check application logs
render logs -s vacation-preferences --tail
```

#### Lambda Functions:
```bash
# Check function configuration
aws lambda get-function --function-name bookings-mcp-server

# View recent logs
aws logs tail /aws/lambda/bookings-mcp-server --follow

# Test function directly
aws lambda invoke --function-name bookings-mcp-server --payload '{}' response.json
```

#### Firebase Authentication:
```bash
# Verify Firebase project configuration
# Check Firebase console for authentication events
# Validate service account key permissions
```

### Recovery Procedures:

#### Service Restart:
```bash
# Restart Spring Boot service on Render
render services restart vacation-preferences

# Redeploy Lambda functions
cd terraform
terraform apply -replace=aws_lambda_function.bookings_mcp_server
```

#### Database Recovery:
```bash
# Check database status on Render
# Restore from backup if necessary
# Run database migrations
cd spring-services/vacation-preferences
./gradlew flywayMigrate
```

## 📈 Scaling Considerations

### Free Tier Limitations:
- **Render**: 512MB RAM, sleeps after inactivity
- **AWS Lambda**: 1M requests/month, 400,000 GB-seconds compute
- **Firebase Auth**: 50,000 monthly active users
- **PostgreSQL**: 1GB storage, 100 connections

### Scaling Options:
1. **Render Pro Plan**: More memory and no sleeping
2. **AWS Lambda Provisioned**: Consistent performance
3. **Caching Layer**: Redis for frequently accessed data
4. **CDN**: CloudFlare for static assets

## 🔒 Security Considerations

### Production Security Checklist:
- [ ] **Secrets Management**: All secrets in environment variables
- [ ] **HTTPS Everywhere**: TLS for all external communications
- [ ] **Firebase Rules**: Properly configured authentication rules
- [ ] **API Rate Limiting**: Implemented in Spring Boot service
- [ ] **CORS Configuration**: Restrictive CORS policy
- [ ] **Dependency Updates**: Regular security updates
- [ ] **Monitoring**: Security event logging and alerting

### Security Monitoring:
```bash
# Check for security vulnerabilities
# Spring Boot
cd spring-services/vacation-preferences
./gradlew dependencyCheckAnalyze

# Node.js
cd lambdas/bookings-mcp
npm audit

# Python
cd web
pip-audit
```

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [AWS Lambda Developer Guide](https://docs.aws.amazon.com/lambda/)
- [Render Documentation](https://render.com/docs)
- [Firebase Authentication Guide](https://firebase.google.com/docs/auth)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)

## 🆘 Support

For issues and questions:
1. Check the troubleshooting section above
2. Review application logs and metrics
3. Consult the ADR documents in `/docs/architecture/`
4. Create an issue in the GitHub repository