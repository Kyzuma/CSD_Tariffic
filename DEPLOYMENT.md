# Tariffic Deployment Guide

This guide covers deploying the Tariffic application stack to an AWS EC2 instance.

## Application Stack

- **Backend:** Spring Boot API (Port 8080)
- **Notification Service:** Spring Boot WebSocket (Port 8081)
- **RAG Service:** Python Flask/FastAPI (Port 5000)
- **PostgreSQL:** Database (Port 5432)
- **Redis:** Cache/Message broker (Port 6379)
- **Traefik:** Reverse proxy (Ports 80, 443)
- **Caddy:** Frontend web server (Port 80)

## EC2 Requirements

### Recommended Instance

**Instance Type:** `t3.large` (2 vCPU, 8GB RAM)
- Suitable for production workload
- Can handle all services comfortably
- Costs ~$60-70/month (us-east-1)

**Minimum:** `t3.medium` (2 vCPU, 4GB RAM)
- For testing/development
- May struggle under load
- Costs ~$30-35/month

**Heavy ML workload:** `t3.xlarge` (4 vCPU, 16GB RAM)
- If RAG service uses large models
- Better performance for AI workloads

### AMI (Operating System)

**Recommended:** Amazon Linux 2023
- AMI ID: Search for "Amazon Linux 2023 AMI" in EC2 console
- Free tier eligible
- Optimized for AWS

**Alternative:** Ubuntu Server 22.04 LTS
- AMI ID: Search for "Ubuntu Server 22.04 LTS" in EC2 console
- More familiar to many developers

### Storage

**Root Volume:** 30-50 GB GP3
- Docker images require space
- Database and logs need room to grow

### Security Group

Create a security group with these rules:

| Type | Port | Source | Description |
|------|------|--------|-------------|
| SSH | 22 | Your IP | SSH access |
| HTTP | 80 | 0.0.0.0/0 | Web traffic |
| HTTPS | 443 | 0.0.0.0/0 | Secure web traffic (optional) |

## Deployment Methods

### Method 1: Manual Setup (Recommended for first time)

1. **Launch EC2 Instance**
   - Choose your instance type (t3.large recommended)
   - Select Amazon Linux 2023 AMI
   - Configure 30-50 GB storage
   - Apply security group with ports 22, 80, 443
   - Create or select an SSH key pair
   - Launch instance

2. **Allocate and Associate Elastic IP**
   ```bash
   # In AWS Console: EC2 > Elastic IPs > Allocate > Associate with your instance
   ```

3. **Configure DNS**
   - Point your domains to the Elastic IP:
     - `trade-term-hub.kainoaho.com` → Elastic IP
     - `api.kainoaho.com` → Elastic IP
     - `ws.kainoaho.com` → Elastic IP
     - `rag.kainoaho.com` → Elastic IP
     - `traefik-csd.kainoaho.com` → Elastic IP

4. **SSH into Instance**
   ```bash
   ssh -i your-key.pem ec2-user@<elastic-ip>
   ```

5. **Run Setup Script**
   ```bash
   # Upload the setup script
   scp -i your-key.pem ec2-setup.sh ec2-user@<elastic-ip>:~

   # SSH in and run it
   ssh -i your-key.pem ec2-user@<elastic-ip>
   chmod +x ec2-setup.sh
   ./ec2-setup.sh

   # Log out and back in for docker group to take effect
   exit
   ssh -i your-key.pem ec2-user@<elastic-ip>
   ```

6. **Clone Repository**
   ```bash
   cd ~/apps
   git clone <your-repo-url> CSD_Tariffic
   cd CSD_Tariffic
   ```

7. **Configure Environment Files**
   Create the required `.env` files:

   ```bash
   # Backend environment
   nano backend/.env
   # Add your backend environment variables

   # Notification service environment
   nano notification-service/.env
   # Add your notification service variables

   # RAG service environment
   nano rag/.env
   # Add your RAG service variables
   ```

8. **Deploy Application**
   ```bash
   ./deploy.sh
   ```

### Method 2: Automated Setup with User Data

1. **Launch EC2 Instance with User Data**
   - When launching, expand "Advanced details"
   - Copy the contents of `ec2-userdata.sh` into the "User data" field
   - Launch instance
   - Wait 3-5 minutes for setup to complete

2. **SSH and Verify Setup**
   ```bash
   ssh -i your-key.pem ec2-user@<elastic-ip>
   cat ~/SETUP_COMPLETE.txt
   ```

3. **Continue from Step 6 above** (Clone Repository)

## Post-Deployment

### Verify Services

```bash
# Check all containers are running
docker ps

# View logs
docker compose logs -f

# Check specific service
docker compose logs -f backend
```

### Access Services

- Frontend: http://trade-term-hub.kainoaho.com
- Backend API: http://api.kainoaho.com
- WebSocket: http://ws.kainoaho.com
- RAG Service: http://rag.kainoaho.com
- Traefik Dashboard: http://traefik-csd.kainoaho.com

### Useful Commands

```bash
# Stop all services
docker compose down

# Restart a specific service
docker compose restart backend

# View resource usage
docker stats

# Clean up unused images/containers
docker system prune -a

# View Docker networks
docker network ls

# Rebuild and restart
docker compose up -d --build
```

## Maintenance

### Backups

**Database Backup:**
```bash
docker exec tariffic-postgres pg_dump -U postgres CSD > backup_$(date +%Y%m%d).sql
```

**Redis Backup:**
```bash
docker exec tariffic-redis redis-cli SAVE
docker cp tariffic-redis:/data/dump.rdb redis_backup_$(date +%Y%m%d).rdb
```

### Updates

```bash
cd ~/apps/CSD_Tariffic
git pull
docker compose down
docker compose up -d --build
```

### Monitoring

**Check disk space:**
```bash
df -h
```

**Check memory usage:**
```bash
free -h
htop
```

**Check logs:**
```bash
docker compose logs --tail=100 -f
```

## Troubleshooting

### Container won't start
```bash
docker compose logs <service-name>
docker inspect <container-name>
```

### Out of disk space
```bash
docker system prune -a --volumes
```

### Port conflicts
```bash
sudo netstat -tulpn | grep LISTEN
```

### Database connection issues
```bash
docker compose exec postgres psql -U postgres -d CSD
```

### Network issues
```bash
docker network inspect traefik
docker network inspect tariffic-network
```

## Security Recommendations

1. **Use Elastic IP** - Prevents IP changes on restart
2. **Set up CloudWatch** - Monitor logs and metrics
3. **Configure automated backups** - Daily database backups
4. **Use IAM roles** - Instead of hardcoded AWS credentials
5. **Enable AWS Systems Manager** - For easier instance management
6. **Set up alerts** - For high CPU, memory, or disk usage
7. **Regular updates** - Keep Docker images and OS updated
8. **Firewall rules** - Restrict SSH to your IP only

## Cost Optimization

1. **Use t3.medium for dev/test** - Save costs when not under load
2. **Stop instance when not in use** - Development environments
3. **Use Reserved Instances** - Save up to 72% for production (1-3 year commitment)
4. **Monitor costs** - Set up AWS Budget alerts
5. **Clean up unused resources** - Remove old snapshots, unused volumes

## Support

For issues or questions, check:
- Application logs: `docker compose logs`
- System logs: `journalctl -xe`
- Docker status: `systemctl status docker`
