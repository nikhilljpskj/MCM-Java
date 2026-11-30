# 🚀 Mail Campaign Manager (MCM) — Run & Installation Guide

This document provides complete instructions for installing prerequisites, configuring environment variables, running the application across all environments, and testing the end-to-end campaign dispatch workflow.

---

## ⚡ Quick Start (One-Click Execution)

We provide pre-configured launcher scripts in the project root:

### **Windows (Command Prompt / PowerShell)**
Double-click `run.bat` or run in terminal:
```cmd
run.bat
```
Or in PowerShell:
```powershell
.\run.ps1
```

### **Linux / macOS / Git Bash**
```bash
chmod +x run.sh
./run.sh
```

---

## 📋 System Prerequisites

| Software | Minimum Version | Recommended | Purpose |
| :--- | :--- | :--- | :--- |
| **Java JDK** | 17 | OpenJDK 17 or 21 | Application runtime & compilation |
| **Maven** | 3.8+ | 3.9+ (Included via wrapper) | Dependency build & packaging |
| **Docker & Compose** | 20.10+ | Latest Desktop | Containerized Redis 7 & Oracle DB |
| **Git** | 2.30+ | Latest | Version control |

> **Note on Zero-Dependency Local Mode:**  
> The application is pre-configured with **H2 in Oracle compatibility mode** and an **in-memory fallback queue**. You do **not** need Docker, Oracle, or Redis installed just to run, test, and explore the app locally!

---

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/nikhilljpskj/MCM-Java.git
cd MCM-Java
```

### 2. Verify Java Environment
```bash
java -version
```
*Expected: Java 17.x or 21.x.*

---

## 🛠️ Execution Modes

### Mode A: Standalone Local Mode (Default & Fast)
Runs in standard local profile using embedded H2 (Oracle mode), Flyway migrations, and Gmail SMTP:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```
- **Port:** `8080`
- **Database:** In-memory H2 (Oracle Mode with full table schemas applied via Flyway)
- **Redis:** Auto-falls back to resilient in-memory blocking queue if Redis is not running
- **Console URL:** [http://localhost:8080/dashboard](http://localhost:8080/dashboard)

---

### Mode B: Full Production Docker Stack
Launches Redis 7, Oracle Database 23c Free, and the MCM Spring Boot backend container in an isolated bridge network:

```bash
# 1. Start all container services
docker-compose up -d

# 2. Check container health status
docker-compose ps

# 3. View live application logs
docker-compose logs -f mcm-app
```

#### Container Ports & Services:
- **Spring Boot App:** `http://localhost:8080`
- **Redis 7 Alpine:** `localhost:6379`
- **Oracle 23c Free Database:** `localhost:1521` (Service: `FREEPDB1`)

To stop the Docker stack:
```bash
docker-compose down
```

---

### Mode C: Local Spring Boot with External Oracle & Redis
If you want to run Spring Boot locally while using Docker containers for Redis and Oracle:

```bash
# 1. Start only database and cache containers
docker-compose up -d redis oracle-db

# 2. Run Spring Boot with the Oracle profile
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=oracle
```

---

## 🔐 Credentials & Authentication

### Web Admin & Operator Accounts
| Role | Username | Password | Access Privileges |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Full access to campaigns, uploads, dispatch & stats |
| **Operator** | `operator` | `operator123` | Campaign creation & recipient review |

### Database Credentials (H2 Local Mode)
- **H2 Web Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- **JDBC URL:** `jdbc:h2:mem:mcm_db;DB_CLOSE_DELAY=-1;MODE=Oracle;DEFAULT_NULL_ORDERING=HIGH`
- **Username:** `mcm_admin`
- **Password:** `mcm_password`

### Database Credentials (Oracle 23c Docker Mode)
- **JDBC URL:** `jdbc:oracle:thin:@localhost:1521/FREEPDB1`
- **Username:** `mcm_user`
- **Password:** `mcm_pass`

---

## 🌐 Application URL Sitemap

| Component | URL | Description |
| :--- | :--- | :--- |
| **Sign In** | `http://localhost:8080/login` | Responsive authentication screen |
| **Admin Dashboard** | `http://localhost:8080/dashboard` | Main metrics, campaign list & creation modal |
| **Campaign Details** | `http://localhost:8080/campaigns/{id}` | Upload Excel/DOCX, manage controls & inspect deliveries |
| **Interactive Master Portal** | `http://localhost:8080/` or `index.html` | 14-page architectural learning portal & interview hub |
| **System Health Check** | `http://localhost:8080/api/v1/status` | JSON endpoint reporting uptime and system health |
| **Dashboard Stats API** | `http://localhost:8080/api/v1/dashboard/stats` | Real-time campaign delivery stats JSON |
| **Sample Recipient File** | `http://localhost:8080/samples/recipients_sample.xlsx` | Pre-formatted 12-recipient test workbook |
| **Sample DOCX Template** | `http://localhost:8080/samples/campaign_template_sample.docx` | Pre-styled Microsoft Word HTML template |

---

## 🧪 Testing the Application

### 1. Run Automated Unit & Integration Tests
```bash
# Run all tests
.\mvnw.cmd test

# Run a specific test class
.\mvnw.cmd test -Dtest=CampaignViewControllerTest
```

### 2. Live End-to-End Workflow via cURL

#### Step 1: Create a Draft Campaign
```bash
curl -X POST http://localhost:8080/api/v1/campaigns \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Q4 Enterprise Announcement",
    "subject": "Exclusive Update for {{firstName}}",
    "batchSize": 25,
    "pauseDurationSeconds": 2
  }'
```
*Note the returned `"id": 1`.*

#### Step 2: Upload DOCX Email Body Template
```bash
curl -X POST http://localhost:8080/api/v1/campaigns/1/template/docx \
  -u admin:admin123 \
  -F "file=@samples/campaign_template_sample.docx"
```

#### Step 3: Upload Excel Recipients File
```bash
curl -X POST http://localhost:8080/api/v1/campaigns/1/recipients/upload \
  -u admin:admin123 \
  -F "file=@samples/recipients_sample.xlsx"
```

#### Step 4: Launch Batch Delivery
```bash
curl -X PATCH http://localhost:8080/api/v1/campaigns/1/status \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"status": "RUNNING", "reason": "Starting execution"}'
```

#### Step 5: Check Live Statistics
```bash
curl -X GET http://localhost:8080/api/v1/dashboard/stats \
  -u admin:admin123
```

---

## 📦 Building Production JAR

To package the complete standalone Spring Boot executable JAR:
```bash
.\mvnw.cmd clean package -DskipTests
```
The output file is generated at:
```
target/mail-campaign-manager-1.0.0-SNAPSHOT.jar
```

To run the JAR directly:
```bash
java -jar target/mail-campaign-manager-1.0.0-SNAPSHOT.jar
```

---

## ❓ Troubleshooting & FAQs

### 1. Port 8080 is already in use
Specify an alternate port using the `--server.port` argument:
```bash
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8085"
```

### 2. Can I run without Redis installed?
**Yes.** If Redis is offline, the `EmailJobProducer` automatically falls back to an internal Java `LinkedBlockingQueue` to process email jobs in the background without throwing connection errors.

### 3. How do I change the Gmail SMTP App Password?
Set the `SMTP_USER` and `SMTP_PASS` environment variables or update `src/main/resources/application.yml`:
```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your_email@gmail.com
    password: your_app_password
```
*(Remember to use a 16-character Google App Password, not your standard Gmail login password).*
