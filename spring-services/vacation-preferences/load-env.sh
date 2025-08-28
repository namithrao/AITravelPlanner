#!/bin/bash

# Personal Vacation Optimizer - Environment Loading Script
# This script loads environment variables from .env file before starting the Spring Boot application

# Get the project root directory (two levels up from this script)
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ENV_FILE="$PROJECT_ROOT/.env"

# Function to load environment variables from .env file
load_env_vars() {
    if [ -f "$ENV_FILE" ]; then
        echo "Loading environment variables from: $ENV_FILE"
        
        # Export each non-commented line as environment variable
        while IFS= read -r line || [[ -n "$line" ]]; do
            # Skip comments and empty lines
            if [[ $line =~ ^[[:space:]]*# ]] || [[ -z "${line// }" ]]; then
                continue
            fi
            
            # Export the variable
            if [[ $line == *"="* ]]; then
                export "$line"
                # Print variable name (without value for security)
                var_name=$(echo "$line" | cut -d'=' -f1)
                echo "✓ Loaded: $var_name"
            fi
        done < "$ENV_FILE"
        
        echo "Environment variables loaded successfully!"
        echo ""
    else
        echo "WARNING: .env file not found at: $ENV_FILE"
        echo "Please create .env file from .env.template and configure your credentials"
        echo ""
        exit 1
    fi
}

# Load environment variables
load_env_vars

# Execute the command passed to this script
exec "$@"