#!/bin/bash
# EC2 User Data Script for Tariffic Deployment
# This script runs automatically when the EC2 instance is first launched
# Paste this into the "User data" field when launching your EC2 instance

set -e

# Update system
yum update -y

# Install Docker
yum install docker git -y

# Start and enable Docker
systemctl start docker
systemctl enable docker

# Add ec2-user to docker group
usermod -aG docker ec2-user

# Install Docker Compose
DOCKER_COMPOSE_VERSION=$(curl -s https://api.github.com/repos/docker/compose/releases/latest | grep '"tag_name":' | sed -E 's/.*"([^"]+)".*/\1/')
curl -L "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
chmod +x /usr/local/bin/docker-compose

# Install utilities
yum install htop curl wget vim -y

# Configure Docker daemon for production
mkdir -p /etc/docker
cat > /etc/docker/daemon.json <<EOF
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  },
  "live-restore": true
}
EOF

systemctl restart docker

# Create deployment directory
mkdir -p /home/ec2-user/apps
chown ec2-user:ec2-user /home/ec2-user/apps

# Write completion message
cat > /home/ec2-user/SETUP_COMPLETE.txt <<EOF
EC2 Instance Setup Complete!
===========================

Next steps:
1. SSH into the instance
2. Clone your repository:
   cd ~/apps
   git clone <your-repo-url> CSD_Tariffic
3. Configure your .env files
4. Run the deployment script:
   cd CSD_Tariffic
   ./deploy.sh

Installed software:
- Docker $(docker --version)
- Docker Compose $(docker-compose --version)
- Git $(git --version)

Note: You may need to start a new shell session for docker group permissions.
EOF

chown ec2-user:ec2-user /home/ec2-user/SETUP_COMPLETE.txt

echo "User data script completed successfully" > /var/log/userdata.log
