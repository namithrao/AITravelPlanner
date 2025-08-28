# AI Travel Agent 🤖✈️

An intelligent AI-powered travel planning assistant that helps you create personalized vacation itineraries and travel recommendations using Claude Haiku 3.5. Built with modern serverless architecture and enterprise-grade authentication.

![AI Travel Agent Architecture](./img/arch.png)

## 🎯 Key Features

- **🧠 AI-Powered Planning**: Claude Haiku 3.5 generates personalized travel itineraries
- **💬 Conversational Interface**: Natural language interaction for travel requests
- **🔒 Secure Authentication**: Firebase authentication with JWT token validation
- **☁️ Serverless Architecture**: AWS Lambda functions with API Gateway
- **📊 Smart Recommendations**: MCP-based tools for destination and activity suggestions
- **💰 Budget Optimization**: Intelligent cost analysis and budget planning
- **🌍 Global Coverage**: Support for worldwide destinations and travel planning

## 🏗️ Architecture Overview

### Serverless Microservices Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Gradio Web    │    │  AWS Lambda     │    │  Spring Boot    │
│      UI         │    │   Functions     │    │   Service       │
│                 │    │                 │    │                 │
│ - Firebase Auth │────│ - Travel Agent  │────│ - User Prefs    │
│ - Chat Interface│    │ - Claude AI     │    │ - Optimization  │
│ - Travel Forms  │    │ - MCP Server    │    │ - Data Storage  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   PostgreSQL    │
                    │   Database      │
                    │  (Render.com)   │
                    └─────────────────┘
```

## 🛠️ Technology Stack

### Backend Services
- **AI Agent**: Python 3.13 + AWS Lambda + Amazon Bedrock (Claude Haiku 3.5)
- **MCP Server**: Node.js 22.x + AWS Lambda (vacation planning tools)
- **Spring Boot**: Java 17 + PostgreSQL (user preferences and optimization)
- **Authentication**: Firebase Auth + custom JWT authorizers

### Infrastructure
- **AWS**: Lambda, API Gateway, S3, DynamoDB, CloudWatch
- **Render.com**: Spring Boot hosting + PostgreSQL database
- **Terraform**: Infrastructure as Code for AWS resources

### Frontend
- **Gradio**: Python web UI framework for conversational interface
- **FastAPI**: Backend API server with session management
- **Firebase SDK**: Client-side authentication

## 🚀 Quick Start

### Prerequisites
```bash
# Required tools
node --version         # Node.js 22.x
python --version       # Python 3.11+
java --version         # Java 17
aws --version          # AWS CLI
terraform --version    # Terraform 1.6+
```

### Setup Steps

1. **Clone the repository**
```bash
git clone https://github.com/namithrao/AITravelPlanner.git
cd AITravelPlanner
```

2. **Configure Firebase**
- Create Firebase project at https://console.firebase.google.com/
- Enable Authentication with Email/Password
- Add service account key to `spring-services/vacation-preferences/src/main/resources/firebase-service-account.json`

3. **Configure AWS**
```bash
aws configure
# Enter your AWS Access Key ID and Secret Access Key
# Set region to us-east-1 (required for Bedrock)
```

4. **Deploy AWS Infrastructure**
```bash
cd terraform
terraform init
terraform apply
```

5. **Set up Environment**
```bash
# Create .env file with your configuration
cp .env.example .env
# Edit .env with your Firebase and AWS credentials
```

6. **Install Dependencies**
```bash
# Lambda functions
cd lambdas/bookings-mcp && npm install
cd ../agent-authorizer && npm install
cd ../mcp-authorizer && npm install

# Web UI
cd ../../web && pip install -r requirements.txt
```

7. **Start the Application**
```bash
# Start Spring Boot service (if running locally)
cd spring-services/vacation-preferences
./gradlew bootRun

# Start Web UI
cd web
python app.py

# Access at http://localhost:8000
```

## 💬 How to Use

1. **Authentication**: Sign up or login with email/password or Google OAuth
2. **Start Conversation**: Use the chat interface to describe your travel preferences
3. **Get Recommendations**: Ask for destination suggestions, activities, or full itineraries
4. **Refine Plans**: Interact with the AI to modify and optimize your travel plans

### Example Conversations

```
You: "I want to visit somewhere warm in November and am interested in the Seven Wonders of the World"

AI Travel Agent: "Based on your preferences for warm weather in November and interest in the Seven Wonders, I'd recommend..."

You: "What would a 7-day itinerary look like for Jordan?"

AI Travel Agent: "Here's a suggested 7-day Jordan itinerary focusing on Petra..."
```

## 🔧 Configuration

### Environment Variables

Create a `.env` file with the following configuration:

```bash
# Firebase Configuration
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_WEB_API_KEY=your-firebase-web-api-key

# AWS Configuration
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=your-aws-access-key
AWS_SECRET_ACCESS_KEY=your-aws-secret-key

# Bedrock Model Configuration
BEDROCK_MODEL_ID=anthropic.claude-3-5-haiku-20241022-v1:0

# Spring Boot Service
SPRING_BOOT_SERVICE_URL=https://your-app.onrender.com
DATABASE_URL=postgresql://user:pass@host:port/db

# Security
JWT_SIGNATURE_SECRET=your-jwt-secret-key
```

## 🧪 Testing

### Health Checks
```bash
# Spring Boot service
curl http://localhost:8080/actuator/health

# Lambda functions
curl https://your-api-gateway-url/dev/
```

### Integration Testing
```bash
# Run Spring Boot tests
cd spring-services/vacation-preferences
./gradlew test

# Test Lambda functions
cd lambdas/bookings-mcp
npm test
```

## 📊 Monitoring & Observability

- **Application Logs**: Structured JSON logging with correlation IDs
- **Health Endpoints**: Spring Boot Actuator endpoints
- **AWS CloudWatch**: Lambda function logs and metrics
- **Custom Metrics**: Travel planning optimization scores

## 🔒 Security

- **Authentication**: Firebase JWT tokens validated at all service boundaries
- **Authorization**: Custom Lambda authorizers for API Gateway
- **HTTPS**: All communications encrypted with TLS
- **Secret Management**: Environment variables for all sensitive configuration
- **Input Validation**: Comprehensive validation on all API endpoints

## 🛠️ Development

### Project Structure
```
├── lambdas/                    # AWS Lambda functions
│   ├── travel-agent/          # Main AI agent (Python + Claude)
│   ├── bookings-mcp/          # MCP server with travel tools (Node.js)
│   ├── agent-authorizer/      # Firebase JWT authorizer
│   └── mcp-authorizer/        # Internal service authorizer
├── spring-services/           # Spring Boot microservice
│   └── vacation-preferences/  # User preferences and optimization
├── web/                       # Gradio web interface
├── terraform/                 # Infrastructure as Code
└── docs/                     # Documentation
```

### Adding New Features

1. **New Travel Tools**: Add to `lambdas/bookings-mcp/tool-*.js`
2. **UI Changes**: Modify `web/app.py` and `web/firebase_auth.py`
3. **Backend Logic**: Update Spring Boot services in `spring-services/`
4. **Infrastructure**: Add Terraform resources in `terraform/modules/`

## 📚 API Documentation

### Travel Agent API
```bash
POST /api/agent
Authorization: Bearer <firebase-jwt>
Content-Type: application/json

{
  "text": "I want to plan a vacation to Japan for 10 days"
}
```

### MCP Server Tools
- `get-user-preferences`: Retrieve user travel preferences
- `get-destination-recommendations`: AI-powered destination suggestions
- `validate-vacation-plan`: Score and validate travel plans
- `optimize-vacation-budget`: Budget optimization recommendations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

- **Documentation**: Check the [docs/](docs/) directory for detailed guides
- **Issues**: Report bugs or request features via GitHub Issues
- **Health Checks**: Use `/actuator/health` endpoints for service status

---

🎉 **Start planning your perfect vacation with AI!** Follow the setup guide above and begin your conversation with the AI travel agent.