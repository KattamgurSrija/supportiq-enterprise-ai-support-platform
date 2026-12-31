# SupportIQ – Enterprise AI Support Platform

An AI-powered customer support and ticket management platform built using Java, Spring Boot, PostgreSQL, Angular, and Generative AI.

## Project Overview

SupportIQ streamlines customer support by allowing customers to submit support tickets through a web portal while support agents manage, track, and resolve tickets through an agent dashboard.

The platform integrates an AI-powered support assistant that provides troubleshooting suggestions using a knowledge base and conversation context.

## Architecture

```mermaid
flowchart TD
    A[Customer Portal - Angular] --> B[Spring Boot REST API]
    C[Agent Portal - Angular] --> B
    B --> D[Spring Security]
    B --> E[Ticket Service]
    B --> F[AI Support Agent]
    E --> G[(PostgreSQL Database)]
    F --> H[Knowledge Base]
    F --> I[Local LLM - Ollama]
    F --> J[Conversation Memory]
```

## Key Features

### Customer Portal
- Customer login and authentication
- Submit support tickets
- Select ticket priority
- Track customer support requests

### Agent Portal
- Secure agent login
- View customer support tickets
- Search and filter tickets
- Track open and resolved tickets
- Update ticket status
- Professional dashboard interface

### AI Support Assistant
- AI-generated troubleshooting suggestions
- Knowledge-base-supported responses
- Conversation context and memory
- Local LLM integration using Ollama
- Support agent workflow integration

### Backend
- RESTful APIs using Spring Boot
- Java 21
- PostgreSQL database integration
- Spring Data JPA and Hibernate
- DTO-based request and response handling
- Input validation
- Exception handling
- Spring Security authentication
- Role-based customer and agent access

### DevOps and Testing
- Docker containerization
- Docker Compose configuration
- Maven build management
- JUnit testing
- Mockito testing
- Integration testing

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| API | REST, JSON |
| Security | Spring Security, HTTP Basic Authentication |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| AI | Spring AI, Ollama, RAG concepts |
| Frontend | Angular, TypeScript, HTML, CSS |
| Testing | JUnit, Mockito |
| Build | Maven |
| DevOps | Docker, Docker Compose |
| Version Control | Git, GitHub |

## Application Architecture

The platform follows a layered architecture:

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Implements ticket management and AI support workflows.
- **Repository Layer:** Communicates with PostgreSQL using Spring Data JPA.
- **AI Layer:** Generates troubleshooting suggestions using an LLM and knowledge base.
- **Frontend Layer:** Provides separate customer and support agent experiences.

## Local Setup

### Prerequisites

- Java 21
- Node.js and npm
- Angular CLI
- PostgreSQL
- Ollama with the configured model
- Docker Desktop
- IntelliJ IDEA or another Java IDE

### Backend

Navigate to:

`backend/supportinq-backend/supportiq-api`

Configure your PostgreSQL database and environment variables.

Example PowerShell configuration:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/supportiq_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="YOUR_LOCAL_DATABASE_PASSWORD"
```

Start the backend:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

`http://localhost:8080`

### Customer Portal

Navigate to:

`frontend/supportiq-customer-portal`

Install dependencies:

```bash
npm install
```

Start Angular:

```bash
ng serve --port 4201
```

Customer Portal:

`http://localhost:4201`

### Agent Portal

Navigate to:

`frontend/support-ui`

Install dependencies:

```bash
npm install
```

Start Angular:

```bash
ng serve --port 62436
```

Agent Portal:

`http://localhost:62436`

### Docker

Backend Docker configuration is available in the backend project.

Build and run using Docker Compose from the directory containing the Compose file:

```bash
docker compose up --build
```

Make sure PostgreSQL and other required services are configured appropriately for your environment.

## Demo Credentials

For local demonstration only:

| Role | Username | Password |
|---|---|---|
| Customer | customer | customer123 |
| Support Agent | agent | agent123 |

Do not use demo credentials or HTTP Basic Authentication as a production authentication strategy.

## Project Goal

SupportIQ demonstrates full-stack enterprise application development combined with AI-assisted customer support, database persistence, REST API design, authentication, testing, and containerization.

## Future Enhancements

- JWT-based authentication
- Cloud deployment on AWS
- Enhanced AI agent orchestration
- Advanced analytics and reporting
- Automated CI/CD pipeline
- Production-grade secrets management

## Author

**Srija Reddy**

GitHub: [KattamgurSrija](https://github.com/KattamgurSrija)

---

*SupportIQ – Smarter, AI-powered customer support.*
