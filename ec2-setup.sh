#!/bin/bash

set -e  # Exit on any error

echo "=========================================="
echo "EC2 Instance Setup for Tariffic"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Detect OS
if [ -f /etc/os-release ]; then
    . /etc/os-release
    OS=$ID
    VERSION=$VERSION_ID
else
    echo -e "${RED}✗ Cannot detect OS${NC}"
    exit 1
fi

echo -e "${BLUE}Detected OS: $OS $VERSION${NC}"
echo ""

# Update system
echo "Updating system packages..."
if [ "$OS" = "amzn" ]; then
    sudo yum update -y
elif [ "$OS" = "ubuntu" ]; then
    sudo apt-get update -y
    sudo apt-get upgrade -y
else
    echo -e "${RED}✗ Unsupported OS: $OS${NC}"
    exit 1
fi
echo -e "${GREEN}✓ System updated${NC}"
echo ""

# Install Docker
echo "Installing Docker..."
if [ "$OS" = "amzn" ]; then
    # Amazon Linux 2023
    sudo yum install docker -y

elif [ "$OS" = "ubuntu" ]; then
    # Ubuntu
    sudo apt-get install -y \
        ca-certificates \
        curl \
        gnupg \
        lsb-release

    # Add Docker's official GPG key
    sudo mkdir -p /etc/apt/keyrings
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

    # Set up repository
    echo \
      "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
      $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

    # Install Docker Engine
    sudo apt-get update -y
    sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
fi

# Start and enable Docker
sudo systemctl start docker
sudo systemctl enable docker
echo -e "${GREEN}✓ Docker installed and started${NC}"
echo ""

# Add user to docker group
echo "Adding current user to docker group..."
sudo usermod -aG docker $USER
echo -e "${GREEN}✓ User added to docker group${NC}"
echo ""

# Install Docker Compose (standalone version for Amazon Linux)
if [ "$OS" = "amzn" ]; then
    echo "Installing Docker Compose..."
    DOCKER_COMPOSE_VERSION=$(curl -s https://api.github.com/repos/docker/compose/releases/latest | grep '"tag_name":' | sed -E 's/.*"([^"]+)".*/\1/')
    sudo curl -L "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    sudo chmod +x /usr/local/bin/docker-compose
    echo -e "${GREEN}✓ Docker Compose installed${NC}"
    echo ""
fi

# Install Git
echo "Installing Git..."
if [ "$OS" = "amzn" ]; then
    sudo yum install git -y
elif [ "$OS" = "ubuntu" ]; then
    sudo apt-get install git -y
fi
echo -e "${GREEN}✓ Git installed${NC}"
echo ""

# Install additional utilities
echo "Installing additional utilities..."
if [ "$OS" = "amzn" ]; then
    sudo yum install htop curl wget vim -y
elif [ "$OS" = "ubuntu" ]; then
    sudo apt-get install htop curl wget vim -y
fi
echo -e "${GREEN}✓ Utilities installed${NC}"
echo ""

# Configure Docker daemon for production
echo "Configuring Docker daemon..."
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json > /dev/null <<EOF
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  },
  "live-restore": true
}
EOF
sudo systemctl restart docker
echo -e "${GREEN}✓ Docker daemon configured${NC}"
echo ""

# Create deployment directory
echo "Creating deployment directory..."
mkdir -p ~/apps
cd ~/apps
echo -e "${GREEN}✓ Deployment directory created at ~/apps${NC}"
echo ""

# Display versions
echo "=========================================="
echo "Installation Summary"
echo "=========================================="
echo ""
echo "Docker version:"
docker --version
echo ""
echo "Docker Compose version:"
if [ "$OS" = "amzn" ]; then
    docker-compose --version
elif [ "$OS" = "ubuntu" ]; then
    docker compose version
fi
echo ""
echo "Git version:"
git --version
echo ""

echo -e "${GREEN}=========================================="
echo "✓ EC2 Setup Complete!"
echo "==========================================${NC}"
echo ""
echo -e "${YELLOW}IMPORTANT: You need to log out and log back in for docker group changes to take effect.${NC}"
echo ""
echo "Next steps:"
echo "  1. Log out and log back in (or run: newgrp docker)"
echo "  2. Clone your repository:"
echo "     cd ~/apps"
echo "     git clone <your-repo-url> CSD_Tariffic"
echo "  3. Configure your .env files"
echo "  4. Run the deployment script:"
echo "     cd CSD_Tariffic"
echo "     ./deploy.sh"
echo ""
echo "Optional: Configure automatic backups for Docker volumes"
echo "Optional: Set up CloudWatch logging"
echo ""
