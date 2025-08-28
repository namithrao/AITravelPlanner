#!/bin/bash

# Default values
DST_FILE_NAME="./.env"
FIREBASE_PROJECT_ID=""
FIREBASE_WEB_API_KEY=""
FIREBASE_SERVICE_ACCOUNT_KEY=""
USE_DEFAULTS=false

# Function to display usage information
usage() {
    echo "Usage: $0 [options]"
    echo "Options:"
    echo "  -p, --project-id ID       Firebase Project ID"
    echo "  -k, --api-key KEY         Firebase Web API Key"
    echo "  -s, --service-account KEY Base64 encoded Firebase Service Account Key JSON"
    echo "  -d, --defaults            Use default values without prompting"
    echo "  -h, --help                Display this help message"
    echo ""
    echo "If options are not provided, the script will interactively prompt for values."
    echo ""
    echo "Example:"
    echo "  $0 -p my-firebase-project -k AIzaSyBvO... -s ewogICJ0eXBlIjogInNlcnZpY2VfYWNjb3VudCIs..."
    echo "  $0 --defaults  # Use default values without prompting"
    exit 1
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    key="$1"
    case $key in
        -p|--project-id)
            FIREBASE_PROJECT_ID="$2"
            shift 2
            ;;
        -k|--api-key)
            FIREBASE_WEB_API_KEY="$2"
            shift 2
            ;;
        -s|--service-account)
            FIREBASE_SERVICE_ACCOUNT_KEY="$2"
            shift 2
            ;;
        -d|--defaults)
            USE_DEFAULTS=true
            shift
            ;;
        -h|--help)
            usage
            ;;
        *)
            echo "Unknown option: $1"
            usage
            ;;
    esac
done

# Default values (replace with your Firebase project values)
DEFAULT_FIREBASE_PROJECT_ID="aitravelagent-5211d"
DEFAULT_FIREBASE_WEB_API_KEY="AIzaSyC8uNEzN3WbHKfdCczvyD5IpTfQisiJeNQ"
DEFAULT_FIREBASE_SERVICE_ACCOUNT_KEY="ewogICJ0eXBlIjogInNlcnZpY2VfYWNjb3VudCIsCiAgInByb2plY3RfaWQiOiAiYWl0cmF2ZWxhZ2VudC01MjExZCIsCiAgInByaXZhdGVfa2V5X2lkIjogIjU5ZGFkMTQzZGNhZGIzM2Y0ZmU5OTZjNjA0NmM3OWZjNTE5Y2QyMjUiLAogICJwcml2YXRlX2tleSI6ICItLS0tLUJFR0lOIFBSSVZBVEUgS0VZLS0tLS1cbk1JSUV2QUlCQURBTkJna3Foa2lHOXcwQkFRRUZBQVNDQktZd2dnU2lBZ0VBQW9JQkFRQzBOa1hyYXJXSnBEVnNcbndHVzNMakdYdGxtaUQzSGVZSUN6V2xiZms5V0NhbDZHRWZWTkdaR0txU2RxdG9DWlJnM1hMSGpTY1RPcVFRM01cbjljSkFuejRkQmRSc2Evbjcrd3VBOGxYWm82Z2lLQ1hoZy9KSUkvR09KTHB0VzJzVENYbG81bVRzSTJXZXpZc1lcbldMeSt0M2NYV2ZZTlU3alZ6NFFjdGxPeGdZSnF3WG5xeDd4L0NFL21xZkdDS0ZsblNNZjRUS2g2YU5lQmpqbnhcbmsyeGNaVDZZNFpqT2x1UkZlK1BaR3diNXB1RU1wZ0JJZlE5Z1RRanprejBLMDdKdWpLZ2dzZlp4WDZxRDJ0bXVcblIyUXJsREZSaDRXajFxYlowbUhKckxlRmhTUmZwTlJZRml6WEFCNWtFa2RFMTIyc1NCL0ZqQWJrZndyMDg0bERcbjc2QWo3MnpEQWdNQkFBRUNnZ0VBRi8xdG0yUkRoeG8yczg1OCsrdGVBTGlaVldDVytQMHNiNGtrTFhQaHBXWFdcbjhDUVloL1g5RVB5L0JEbGRXZDkxM09JaVhMNjRjUDY0cSszcURtNDV6T1ZIY2xPQmMzdVNVWGZHZy9MWERBei9cbmdLRHZCNDdPdGtIS0ZqVm9SZlYvUUdsWW9BZ3FScW40SXFWQUl4SUxVWVFtcENtSlhvcUIwaUlDSVl3ckQxNDVcbkFob2FwNFRKd25GYWUydWZqbFZzM2lZUHM4enJBNkk3UFJuT202anNQVThnRzNpbm5qOUlHZjRBTGo3WlVqV29cbkhoTzV4amluRjNkNlM4Y3NEMVVBY2FFVUNnTjY2TVowRWwxYmUvOWRtTFFTSkd6U001OW5sUXN5WndCZEd1SlRcbnh6ano2aGh1U29QVmhWZGMvbXZIVW5ITVcxTlRtS3ZRdkpEdUdLQ1hxUUtCZ1FENkZmQU5mRlR6UHZ6Y01Ca2xcbitLL0NpNGZyNmdPY0ZSSzU5azUyY3pkL3FlSmZwU0J2THRkd0NYSjRKVUdYUWJRUGwvL1pZZTVPdmRRVG9EL3pcblJGZGs3Sm1qT0Q0WE0reTV2VlhEaUk2WmloV28rK1dicncyMjRRS2VkK1EzZ3ZTT243TzQxK201blN2eThYdWxcbmhoWFpmaTFCSkJLcnZIZ2VhVWlzQkZtQVpRS0JnUUM0ZVU3VmdwaEFHMmNHRHhYVlNsd0N2MkdySU9IK3dWRDBcbnZQdHZYa2diMk5LRmQxWTU0dkZOUkFWV0N4Y3Q5c0ZSbENodTFUOW1NbUtJUHYrZC9nUHU4TXV6TzBJS2hEV0tcbmRsL2ExV09VMHJ0cmpYNmdOVEpXTmc4TGhTdUNsOTIwbnhrL1gzTkRiTko1QjJIdkg1Sk5oNkRaZFBZOUM2NjNcbmlVc1BnUG1pQndLQmdCcUVXdmpERnlyWG9lNGk5M2VzUDg2c0J0Ui84clFKRS93OTNxSDJvNHJZMDVUNnFFN0JcbnM3eEFkQy9ERzRwVFFDbHJINGpJTm9HSTVVVFRlQlJ1U2FuODRHbUxIQ0pQc2lrYnAwMWRYR2x4Vjh5Y01RTnBcbjgxVlIxSHBERWlMRXN2T3dnVmozSStRM2d5SjJjbnJobGMyQzhIOTR1TFlXL05HVXJrejNCUnAxQW9HQUhxejlcbmNQL0FkWmlZN3liL0NITFBEaDNwRGQzdjlyOEt5VWZMdjk4N3VuVzV2RHYxK0xaR1RnVHJwajA5NDRUTzdOUG9cblRWWGtyd2ZkM3E0ckw0aVgrdG5MNWNnSzJWalcxbW1NMHdUOUJEaHV0aG5YWHFpNThDQVpMRjgrdHY2dC9XVWZcbmU2eFJySHFpSFVJZkJQYUpDNTlzSGYwWEhWdWQrQ002ZWgrR1kyMENnWUJxR01tWDZkZFkyVC94bXQ3L0wvcWFcbmxYMkFKazBzdGhGaG0zb2tDVmpENndvbXhZT0lLcVNUUW8zbDY0QTBOU0VnSnlYd1JlRnRqUUF6TW5saEQzeE5cbjBPR2cyRG0yK2ZvKzhYYXF5c2t5NzFCbDE1ejN2c1NIVEdBb2NNc0ZtcUdSVVRLWmkyUGFsT0ljR1lWbzhiR1lcbk5NQndiVU5Mb0Mrc2ZKN3FTTHpjY3c9PVxuLS0tLS1FTkQgUFJJVkFURSBLRVktLS0tLVxuIiwKICAiY2xpZW50X2VtYWlsIjogImZpcmViYXNlLWFkbWluc2RrLWZic3ZjQGFpdHJhdmVsYWdlbnQtNTIxMWQuaWFtLmdzZXJ2aWNlYWNjb3VudC5jb20iLAogICJjbGllbnRfaWQiOiAiMTA3NDExMDczNTMxMzA3NjI1ODA4IiwKICAiYXV0aF91cmkiOiAiaHR0cHM6Ly9hY2NvdW50cy5nb29nbGUuY29tL28vb2F1dGgyL2F1dGgiLAogICJ0b2tlbl91cmkiOiAiaHR0cHM6Ly9vYXV0aDIuZ29vZ2xlYXBpcy5jb20vdG9rZW4iLAogICJhdXRoX3Byb3ZpZGVyX3g1MDlfY2VydF91cmwiOiAiaHR0cHM6Ly93d3cuZ29vZ2xlYXBpcy5jb20vb2F1dGgyL3YxL2NlcnRzIiwKICAiY2xpZW50X3g1MDlfY2VydF91cmwiOiAiaHR0cHM6Ly93d3cuZ29vZ2xlYXBpcy5jb20vcm9ib3QvdjEvbWV0YWRhdGEveDUwOS9maXJlYmFzZS1hZG1pbnNkay1mYnN2YyU0MGFpdHJhdmVsYWdlbnQtNTIxMWQuaWFtLmdzZXJ2aWNlYWNjb3VudC5jb20iLAogICJ1bml2ZXJzZV9kb21haW4iOiAiZ29vZ2xlYXBpcy5jb20iCn0K"

# If using defaults flag is set, use default values without prompting
if [ "$USE_DEFAULTS" = true ]; then
    echo "Using default values without prompting..."
    FIREBASE_PROJECT_ID="$DEFAULT_FIREBASE_PROJECT_ID"
    FIREBASE_WEB_API_KEY="$DEFAULT_FIREBASE_WEB_API_KEY"
    FIREBASE_SERVICE_ACCOUNT_KEY="$DEFAULT_FIREBASE_SERVICE_ACCOUNT_KEY"
else
    # Interactive prompts for missing values
    if [ -z "$FIREBASE_PROJECT_ID" ]; then
        read -p "Enter Firebase Project ID [$DEFAULT_FIREBASE_PROJECT_ID]: " FIREBASE_PROJECT_ID_INPUT
        FIREBASE_PROJECT_ID=${FIREBASE_PROJECT_ID_INPUT:-$DEFAULT_FIREBASE_PROJECT_ID}
    fi

    if [ -z "$FIREBASE_WEB_API_KEY" ]; then
        read -p "Enter Firebase Web API Key [$DEFAULT_FIREBASE_WEB_API_KEY]: " FIREBASE_WEB_API_KEY_INPUT
        FIREBASE_WEB_API_KEY=${FIREBASE_WEB_API_KEY_INPUT:-$DEFAULT_FIREBASE_WEB_API_KEY}
    fi

    if [ -z "$FIREBASE_SERVICE_ACCOUNT_KEY" ]; then
        echo "Enter Firebase Service Account Key (base64 encoded JSON):"
        echo "To encode your service account key file: base64 -i path/to/serviceAccountKey.json"
        read -p "Service Account Key (press Enter to use default): " -s FIREBASE_SERVICE_ACCOUNT_KEY_INPUT
        echo ""
        FIREBASE_SERVICE_ACCOUNT_KEY=${FIREBASE_SERVICE_ACCOUNT_KEY_INPUT:-$DEFAULT_FIREBASE_SERVICE_ACCOUNT_KEY}
    fi
fi

echo "> Setting up Firebase environment variables in $DST_FILE_NAME"
echo "> Using Firebase Project ID: $FIREBASE_PROJECT_ID"
echo "> Using Firebase Web API Key: ${FIREBASE_WEB_API_KEY:0:10}..."
echo "> Using Service Account Key: ${FIREBASE_SERVICE_ACCOUNT_KEY:0:10}..."

# Create or overwrite .env file
touch $DST_FILE_NAME

# Firebase Configuration
echo "# Firebase Configuration" > $DST_FILE_NAME
echo "FIREBASE_PROJECT_ID=\"$FIREBASE_PROJECT_ID\"" >> $DST_FILE_NAME
echo "FIREBASE_WEB_API_KEY=\"$FIREBASE_WEB_API_KEY\"" >> $DST_FILE_NAME
echo "FIREBASE_SERVICE_ACCOUNT_KEY=\"$FIREBASE_SERVICE_ACCOUNT_KEY\"" >> $DST_FILE_NAME

# Get the Agent Endpoint URL from Terraform state
echo "> Retrieving AGENT_ENDPOINT_URL from Terraform state"
TERRAFORM_DIR="../terraform"
if [ -d "$TERRAFORM_DIR" ]; then
    cd $TERRAFORM_DIR

    # Extract the invoke_url from the API Gateway stage
    AGENT_ENDPOINT_URL=$(terraform state show module.agent.aws_api_gateway_stage.agent_stage 2>/dev/null | grep invoke_url | awk -F'= ' '{print $2}' | tr -d '"')

    if [ -z "$AGENT_ENDPOINT_URL" ]; then
        echo "WARNING: Could not retrieve AGENT_ENDPOINT_URL from Terraform state"
        read -p "Enter Agent Endpoint URL [http://localhost:8000/api/agent]: " AGENT_ENDPOINT_URL_INPUT
        AGENT_ENDPOINT_URL=${AGENT_ENDPOINT_URL_INPUT:-"http://localhost:8000/api/agent"}
    fi

    cd - > /dev/null
else
    echo "WARNING: Terraform directory not found at $TERRAFORM_DIR"
    read -p "Enter Agent Endpoint URL [http://localhost:8000/api/agent]: " AGENT_ENDPOINT_URL_INPUT
    AGENT_ENDPOINT_URL=${AGENT_ENDPOINT_URL_INPUT:-"http://localhost:8000/api/agent"}
fi

echo "# Agent Endpoint URL" >> $DST_FILE_NAME
echo "AGENT_ENDPOINT_URL=\"$AGENT_ENDPOINT_URL\"" >> $DST_FILE_NAME

# Add session secret key
echo "# Session Secret Key" >> $DST_FILE_NAME
echo "SESSION_SECRET_KEY=\"$(openssl rand -hex 32)\"" >> $DST_FILE_NAME

echo ""
echo "Firebase environment variables have been set up in $DST_FILE_NAME"
echo "AGENT_ENDPOINT_URL: $AGENT_ENDPOINT_URL"
echo ""
echo "You can now start the application with:"
echo "cd web && python app.py"
echo ""
echo "To set up your Firebase project:"
echo "1. Go to https://console.firebase.google.com/"
echo "2. Create a new project or select existing one"
echo "3. Enable Authentication and add Google/Email providers"
echo "4. Generate a service account key from Project Settings > Service Accounts"
echo "5. Get your Web API key from Project Settings > General"