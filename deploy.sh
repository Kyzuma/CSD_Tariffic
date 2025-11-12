#!/bin/bash

set -e  # Exit on any error

echo "=========================================="
echo "Tariffic Deployment Setup Script"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if Docker is running
echo "Checking Docker..."
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}✗ Docker is not running. Please start Docker and try again.${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Docker is running${NC}"
echo ""

# Check for required environment files
echo "Checking for environment files..."
MISSING_ENV=0

if [ ! -f "./backend/.env" ]; then
    echo -e "${YELLOW}⚠ Warning: ./backend/.env not found${NC}"
    MISSING_ENV=1
fi

if [ ! -f "./notification-service/.env" ]; then
    echo -e "${YELLOW}⚠ Warning: ./notification-service/.env not found${NC}"
    MISSING_ENV=1
fi

if [ ! -f "./rag/.env" ]; then
    echo -e "${YELLOW}⚠ Warning: ./rag/.env not found${NC}"
    MISSING_ENV=1
fi

if [ $MISSING_ENV -eq 1 ]; then
    echo ""
    echo -e "${YELLOW}Some .env files are missing. Services may fail to start without proper configuration.${NC}"
    read -p "Do you want to continue anyway? (y/n) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "Deployment cancelled."
        exit 1
    fi
else
    echo -e "${GREEN}✓ All environment files found${NC}"
fi
echo ""

# Check for Caddyfile
echo "Checking for Caddyfile..."
if [ ! -f "./caddy/Caddyfile" ]; then
    echo -e "${RED}✗ ./caddy/Caddyfile not found${NC}"
    echo "Please create a Caddyfile before deploying."
    exit 1
fi
echo -e "${GREEN}✓ Caddyfile found${NC}"
echo ""

# Create traefik network if it doesn't exist
echo "Setting up Docker networks..."
if docker network inspect traefik > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Traefik network already exists${NC}"
else
    echo "Creating traefik network..."
    docker network create traefik
    echo -e "${GREEN}✓ Traefik network created${NC}"
fi
echo ""

# Build Docker images
echo "Building Docker images..."
echo "This may take several minutes..."
docker compose build --no-cache
echo -e "${GREEN}✓ Docker images built successfully${NC}"
echo ""

# Start services
echo "Starting services..."
echo ""
read -p "Start in detached mode? (y/n) " -n 1 -r
echo ""

if [[ $REPLY =~ ^[Yy]$ ]]; then
    docker compose up -d
    echo ""
    echo -e "${GREEN}=========================================="
    echo "✓ Deployment Complete!"
    echo "==========================================${NC}"
    echo ""
    echo "Services are running in detached mode."
    echo ""
    echo "To view logs: docker compose logs -f"
    echo "To stop services: docker compose down"
    echo ""
    echo "Available endpoints:"
    echo "  - Traefik Dashboard: http://traefik-csd.kainoaho.com"
    echo "  - Frontend: http://trade-term-hub.kainoaho.com"
    echo "  - Backend API: http://api.kainoaho.com"
    echo "  - WebSocket: http://ws.kainoaho.com"
    echo "  - RAG Service: http://rag.kainoaho.com"
else
    echo "Starting in foreground mode (Ctrl+C to stop)..."
    docker compose up
fi
