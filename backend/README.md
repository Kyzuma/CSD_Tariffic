# 🧪 CS203 Backend Testing Setup  
> *"Need that A+ so I'm trying hard 💪"*

## ✅ Project Setup Overview

This repository contains the backend setup for CS203, including:

- ⚙️ **Basic Spring Boot Application**
- ☁️ **SonarCloud Integration** for static code analysis and quality gate enforcement
- 🔄 **GitHub Actions CI/CD** pipeline for automated linting, testing, dependency checks, and analysis

## 📋 Setup Checklist

### 1. Spring Boot Application
- Simple REST API (`/greeting`)
- Test coverage using **JUnit 5** and **MockMVC**
- Follows a clean folder structure:  
  - `controller/` for REST controllers  
  - `model/` for data classes  
  - `repository/` for data access  
  - `service/` for business logic

### 2. SonarCloud (Free Tier)
- Integrated with GitHub Actions
- Scans for code quality, bugs, and security issues
- Excludes simple models and repositories from coverage and duplication checks
- Fails the build if the **Quality Gate** is not met

### 3. GitHub Actions
- Triggers on `push` and `pull_request` to `main`
- Combined workflow runs:
  - **Linting** (Checkstyle)
  - **Unit tests**
  - **Build**
  - **SonarCloud scan**
- Uses Maven dependency caching for faster builds
- Waits for SonarCloud **Quality Gate result** before completing

## 🛠 Requirements

- Java 21
- Maven
- GitHub repository with Actions enabled
- [SonarCloud Account](https://sonarcloud.io) linked to your GitHub

## 🚀 Quick Start

```bash
# Navigate to backend folder
cd backend

# Run application
./mvnw spring-boot:run

# Run all checks (lint, test, build, coverage, dependency-check)
./mvnw verify

# Run tests only
./mvnw test
```

## 🛡️ Backend Git Pre-commit Hook

To ensure code quality for the backend, set up a pre-commit hook that runs `mvn verify` before every commit.

**Setup (backend only):**

```sh
# From the project root, run:
cp backend/hooks/pre-commit .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

Now, every time you commit changes in the backend, `mvn verify` will run automatically.  
If it fails, the commit will be blocked.

> **Note:**  
> This hook only affects contributors who set it up. Each backend contributor should run the above setup once after cloning the repo.

> **Note:**  
> Git hooks are not shared automatically. Each contributor should run the above setup once after cloning the repo.


## 📑 Notes

- **SonarCloud** configuration is in `backend/sonar-project.properties`.
- **Checkstyle** rules are in `backend/checkstyle.xml`.
- **Maven** plugins for Checkstyle and Dependency-Check are configured in `backend/pom.xml`.
- **GitHub Actions** workflows are in `.github/workflows/`.
- **Simple data models** (like records/POJOs) are excluded from coverage and duplication checks.

