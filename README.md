# InsureFlow — AWS Insurance Claims System

A Spring Boot application demonstrating AWS services
integration for an insurance claims management system.

## AWS Services Used
- S3 — File storage for claim documents
- SQS — Async message queue for claim events
- DynamoDB — Claim status tracking
- Lambda — Automated fraud detection
- SNS — Email notifications
- Secrets Manager — Secure credential storage
- CloudWatch — Monitoring and metrics (in progress)

## Prerequisites
- Java 17+
- Maven 3.8+
- AWS Account with IAM user
- AWS CLI configured

## Setup
1. Clone the repository
2. Copy application-template.properties to application.properties
3. Fill in your AWS resource values
4. Run: mvn spring-boot:run

## API Endpoints
- POST /api/claims/submit         - Submit a new claim
- GET  /api/claims/{id}/files     - List claim files
- GET  /api/claims/{id}/status    - Get claim status
- GET  /api/claims/{id}/download-link - Get presigned URL
- GET  /api/claims/health         - Health check
- GET  /api/secrets/health        - Secrets Manager check

## Architecture
Customer → API → Spring Boot → S3 (file storage)
→ DynamoDB (status)
→ SQS (async events)
→ SNS (notifications)
→ Lambda (fraud check)