# 🧪 CS203 Backend Testing Setup  
>
> *"Need that A+ so I'm trying hard 💪"*

## ✅ Project Setup Overview

This repository contains the backend setup for CS203, including:

- ⚙️ **Basic Spring Boot Application**
- ☁️ **SonarCloud Integration** for static code analysis and quality gate enforcement
- 🔄 **GitHub Actions CI/CD** pipeline for automated linting, testing, build, dependency vulnerability checks, and secret scanning

## 📁 Directory Structure

```
backend/
├── .mvn/                    # Maven wrapper configuration
├── .settings/               # Eclipse IDE settings
├── dev-local/              # Local development configuration files
├── hooks/                  # Git hooks for pre-commit validation
├── http/                   # HTTP client test files
├── src/
│   ├── main/
│   │   ├── java/           # Main application source code
│   │   └── resources/      # Application resources (configs, static files)
│   │       ├── application.yml    # Spring Boot configuration
│   │       └── db/migration/      # Flyway database migration files (do not modify!)
│   └── test/
│       └── java/           # Test source code
├── target/                 # Compiled classes and build artifacts (generated)
├── checkstyle.xml          # Code style rules configuration
├── pom.xml                 # Maven project configuration and dependencies
├── sonar-project.properties # SonarCloud analysis configuration
├── .env                    # Environment variables (not committed)
└── example.env             # Example environment variables template
```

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

- Triggers on `push` to `main` and `feature/ci-pipeline` branches for backend code changes
- Triggers on `pull_request` to `main` for backend code changes
- Sequential workflow pipeline runs:
  1. **TruffleHog Secret Scan** - Detects committed secrets and sensitive data (fails fast)
  2. **Linting** (Checkstyle) - Code style enforcement
  3. **Unit tests** - JUnit test execution
  4. **Build** - Maven package creation
  5. **OWASP Dependency-Check** - Vulnerability scan with CVSS 8+ threshold
  6. **SonarQube Analysis** - Code quality and security analysis
- Uses Maven dependency caching for faster builds
- TruffleHog uses direct installation method for reliable secret detection
- Each job depends on the previous one succeeding (fail-fast pipeline)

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
mvn spring-boot:run

# Run all checks (lint, test, build, coverage, dependency-check)
mvn verify

# Run tests only
mvn test
```

## 🛡️ Backend Git Pre-commit Hook & Secret Protection

To ensure code quality and prevent accidental secret leaks, set up a pre-commit hook that:

- Runs `mvn verify` before every commit
- Blocks commits if any `.env` or environment variable files are staged

**Setup (backend only):**

```sh
# From the project root, run:
cp backend/hooks/pre-commit .git/hooks/pre-commit
cp backend/hooks/pre-push .git/hooks/pre-push
chmod +x .git/hooks/pre-commit .git/hooks/pre-push
```

Now, every time you commit changes in the backend:

- `mvn verify` will run automatically. If it fails, the commit will be blocked.
- If any `.env` or similar files are staged, the commit will be blocked.

> **Note:**  
> This hook only affects contributors who set it up. Each backend contributor should run the above setup once after cloning the repo.
> Git hooks are not shared automatically.

## 🔒 Secret Scanning in CI

The CI pipeline uses **TruffleHog** as the first step to scan for secrets (API keys, tokens, passwords, etc.) in the codebase and git history. The pipeline:

- Installs TruffleHog directly in the runner for reliable detection
- Scans the entire filesystem with `--no-verification` and `--fail` flags
- Runs before any other jobs to fail fast if secrets are detected
- If secrets are found, the entire pipeline fails immediately

**Important:** If TruffleHog detects secrets, you should immediately remove them from your code and git history, then rotate any exposed credentials.

## 📑 Notes

- **SonarCloud** configuration is in `backend/sonar-project.properties`.
- **Checkstyle** rules are in `backend/checkstyle.xml`.
- **Maven** plugins for Checkstyle and Dependency-Check are configured in `backend/pom.xml`.
- **TruffleHog** secret scanning is configured in `.github/workflows/backend-ci-pipeline.yml`.
- **GitHub Actions** workflows are in `.github/workflows/`.
- **Simple data models** (like records/POJOs) are excluded from coverage and duplication checks.
