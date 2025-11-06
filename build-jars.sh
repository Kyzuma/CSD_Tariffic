#!/bin/bash

# Build script for CSD Tariffic Java services
# This script builds both backend and notification-service JARs

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "======================================"
echo "Building CSD Tariffic Java Services"
echo "======================================"
echo ""

# Function to build a service
build_service() {
    local service_name=$1
    local service_path=$2

    echo -e "${YELLOW}Building ${service_name}...${NC}"
    cd "$service_path"

    if mvn clean package -DskipTests; then
        echo -e "${GREEN}✓ ${service_name} built successfully${NC}"
        echo ""
    else
        echo -e "${RED}✗ ${service_name} build failed${NC}"
        exit 1
    fi

    cd - > /dev/null
}

# Get script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# Build backend
build_service "Backend" "$SCRIPT_DIR/backend"

# Build notification-service
build_service "Notification Service" "$SCRIPT_DIR/notification-service"

echo "======================================"
echo -e "${GREEN}All services built successfully!${NC}"
echo "======================================"
echo ""
echo "JAR files created:"
echo "  • backend/target/csd-tarrific-0.0.1-SNAPSHOT.jar"
echo "  • notification-service/target/notification-service-0.0.1-SNAPSHOT.jar"
echo ""
echo "You can now run: docker-compose up -d"
