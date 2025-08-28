#!/bin/bash

echo "🚀 Testing Personal Vacation Optimizer locally..."
echo ""

# Check Java version
echo "✅ Checking Java version..."
java --version
echo ""

# Navigate to Spring Boot directory
cd spring-services/vacation-preferences

# Make gradlew executable
chmod +x gradlew

# Test that Gradle works
echo "✅ Testing Gradle..."
./gradlew --version
echo ""

# Run tests to make sure everything compiles
echo "✅ Running tests to verify compilation..."
./gradlew test --no-daemon
echo ""

if [ $? -eq 0 ]; then
    echo "🎉 All tests passed! Ready to start the service."
    echo ""
    echo "To start the service, run:"
    echo "  ./gradlew bootRun --args='--spring.profiles.active=local'"
    echo ""
    echo "Then test with:"
    echo "  curl http://localhost:8080/actuator/health"
else
    echo "❌ Tests failed. Please check the output above for errors."
    exit 1
fi