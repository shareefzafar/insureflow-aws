# InsureFlow — AWS Insurance Claims System

> A production-grade insurance claims management system built with **Java 17 + Spring Boot 3.5.14** and deployed on **AWS ECS Fargate**, demonstrating real-world integration of 16+ AWS services.

---

## 🏗️ Architecture Overview

```
Client / Postman
       ↓
Application Load Balancer (port 80)
       ↓
ECS Fargate — Spring Boot REST API (port 8080)
       ↓
┌──────────────────────────────────────────────┐
│  S3          → File storage (claims/{id}/)   │
│  DynamoDB    → Claim status tracking         │
│  SQS         → Async event processing        │
│  SNS         → Email notifications           │
│  Lambda      → Automated fraud detection     │
│  Secrets Mgr → Credential management         │
│  CloudWatch  → Metrics, alarms, dashboards   │
│  X-Ray       → Distributed tracing           │
└──────────────────────────────────────────────┘
```

---

## ☁️ AWS Services Used

| Category | Service | Purpose |
|---|---|---|
| Compute | ECS Fargate | Run Spring Boot containers |
| Compute | AWS Lambda | Serverless fraud detection |
| Storage | Amazon S3 | Store claim documents & photos |
| Database | Amazon DynamoDB | Track claim status & audit trail |
| Messaging | Amazon SQS | Async claim event processing |
| Messaging | Amazon SNS | Email alerts to adjusters |
| Security | AWS IAM | Roles, policies, task roles |
| Security | AWS Secrets Manager | Secure credential storage |
| Observability | Amazon CloudWatch | Custom metrics & alarms |
| Observability | AWS X-Ray | Distributed tracing |
| Networking | Application Load Balancer | Route traffic to ECS |
| Registry | Amazon ECR | Docker image storage |

---

## 🚀 Features

### Claim Submission Flow
```
POST /api/claims/submit
       ↓
1. Upload file → S3 (claims/{claimId}/{fileName})
2. Save record → DynamoDB (status: SUBMITTED)
3. Publish event → SQS queue
4. Send email → SNS → Adjuster inbox
5. S3 triggers → Lambda (automatic)
6. Lambda runs fraud check → DynamoDB updated
7. CloudWatch metric recorded
8. X-Ray trace captured
```

### Fraud Detection
- S3 upload automatically triggers Lambda
- Lambda calculates fraud score (0-100)
- DynamoDB status updated: `FRAUD_CHECK_PASSED` or `FRAUD_SUSPECTED`
- SNS alert sent immediately if fraud suspected
- In production: integrates with **Amazon Textract** (OCR) and **Amazon Rekognition** (image analysis)

---

## 📦 Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17+ | [oracle.com/java](https://oracle.com/java) |
| Apache Maven | 3.8+ | [maven.apache.org](https://maven.apache.org) |
| AWS CLI | v2 | [aws.amazon.com/cli](https://aws.amazon.com/cli) |
| Docker Desktop | 24+ | [docker.com](https://docker.com) |
| Git | Latest | [git-scm.com](https://git-scm.com) |
| IntelliJ IDEA | Community | [jetbrains.com/idea](https://jetbrains.com/idea) |

---

## ⚙️ Local Setup

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/insureflow-aws.git
cd insureflow-aws
```

### 2. Configure AWS Credentials
```bash
aws configure
# Enter: Access Key ID, Secret Access Key, Region, Output format
```

Or create credentials file manually:
```ini
# ~/.aws/credentials
[default]
aws_access_key_id=YOUR_ACCESS_KEY_ID
aws_secret_access_key=YOUR_SECRET_ACCESS_KEY

# ~/.aws/config
[default]
region=YOUR_AWS_REGION
output=json
```

### 3. Create application.properties
Copy the template and fill in your values:
```bash
cp src/main/resources/application-template.properties \
   src/main/resources/application.properties
```

Edit `application.properties` with your AWS resource details:
```properties
aws.region=YOUR_REGION
aws.s3.bucket-name=YOUR_BUCKET_NAME
aws.sqs.queue-url=YOUR_SQS_QUEUE_URL
aws.dynamodb.table-name=YOUR_DYNAMODB_TABLE
aws.sns.topic-arn=YOUR_SNS_TOPIC_ARN
```

### 4. Build and Run
```bash
# Build
mvn clean package -DskipTests

# Run
mvn spring-boot:run
```

### 5. Verify
```bash
curl http://localhost:8080/api/claims/health
```

Expected:
```json
{
  "status": "UP",
  "service": "InsureFlow Claims API"
}
```

---

## 🗄️ AWS Resources Required

Create these AWS resources before running:

### S3 Bucket
```bash
aws s3 mb s3://YOUR_BUCKET_NAME --region YOUR_REGION
```

### SQS Queues
```bash
# Dead Letter Queue first
aws sqs create-queue --queue-name insureflow-claims-dlq

# Main queue with DLQ
aws sqs create-queue --queue-name insureflow-claims-queue \
  --attributes '{"RedrivePolicy": "{\"deadLetterTargetArn\":\"YOUR_DLQ_ARN\",\"maxReceiveCount\":\"3\"}"}'
```

### DynamoDB Table
```bash
aws dynamodb create-table \
  --table-name InsureClaims \
  --attribute-definitions \
    AttributeName=claimId,AttributeType=S \
    AttributeName=submittedAt,AttributeType=S \
  --key-schema \
    AttributeName=claimId,KeyType=HASH \
    AttributeName=submittedAt,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST
```

### SNS Topic + Email Subscription
```bash
# Create topic
aws sns create-topic --name insureflow-claim-alerts

# Subscribe email (replace with your email)
aws sns subscribe \
  --topic-arn YOUR_TOPIC_ARN \
  --protocol email \
  --notification-endpoint YOUR_EMAIL@domain.com

# ⚠️ Check your inbox and confirm the subscription!
```

### Secrets Manager
```bash
aws secretsmanager create-secret \
  --name insureflow/dev/config \
  --secret-string '{"db.username":"YOUR_USER","db.password":"YOUR_PASS","api.key":"YOUR_KEY"}'
```

---

## 🌐 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/claims/submit` | Submit a claim with file upload |
| `GET` | `/api/claims/{claimId}/files` | List all files for a claim |
| `GET` | `/api/claims/{claimId}/status` | Get current claim status |
| `GET` | `/api/claims/{claimId}/download-link` | Get presigned S3 download URL |
| `DELETE` | `/api/claims/{claimId}/files/{fileName}` | Delete a claim file |
| `GET` | `/api/claims/health` | Health check |
| `GET` | `/api/secrets/health` | Secrets Manager connectivity |

### Submit a Claim (Postman)
```
POST http://localhost:8080/api/claims/submit
Content-Type: multipart/form-data

Body (form-data):
  claimId  → Text → CLM-001
  file     → File → select any file
```

### Sample Response
```json
{
  "claimId": "CLM-001",
  "fileName": "claim_document.pdf",
  "s3Key": "claims/CLM-001/claim_document.pdf",
  "status": "SUBMITTED",
  "contentType": "application/pdf",
  "fileSizeBytes": 45678,
  "submittedAt": "2026-04-25T15:00:00"
}
```

---

## 🐳 Docker & ECS Deployment

### Build Docker Image
```bash
# Build JAR first
mvn clean package -DskipTests

# Build image
docker build -t insureflow-api .
```

### Push to ECR
```bash
# Authenticate
aws ecr get-login-password --region YOUR_REGION | \
  docker login --username AWS --password-stdin \
  YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com

# Tag
docker tag insureflow-api:latest \
  YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/insureflow-api:latest

# Push
docker push \
  YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/insureflow-api:latest
```

### Deploy to ECS
```bash
# Create cluster
aws ecs create-cluster \
  --cluster-name insureflow-cluster \
  --capacity-providers FARGATE FARGATE_SPOT

# Register task definition
aws ecs register-task-definition \
  --cli-input-json file://task-definition.json

# Create service
aws ecs create-service \
  --cluster insureflow-cluster \
  --service-name insureflow-service \
  --task-definition insureflow-task:1 \
  --desired-count 1 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={...}"

# Check status
aws ecs describe-services \
  --cluster insureflow-cluster \
  --services insureflow-service \
  --query "services[0].{running:runningCount,status:status}"
```

---

## 📁 Project Structure

```
insureflow/
├── src/main/java/com/insureflow/
│   ├── InsureflowApplication.java
│   ├── config/
│   │   ├── CloudWatchConfig.java
│   │   ├── DynamoDbConfig.java
│   │   ├── S3Config.java
│   │   ├── SnsConfig.java
│   │   ├── SqsConfig.java
│   │   ├── WebConfig.java
│   │   └── XRayConfig.java
│   ├── controller/
│   │   ├── ClaimController.java
│   │   └── SecretsController.java
│   ├── model/
│   │   ├── Claim.java
│   │   ├── ClaimEvent.java
│   │   └── ClaimRecord.java
│   └── service/
│       ├── CloudWatchService.java
│       ├── DynamoDbService.java
│       ├── S3Service.java
│       ├── SecretsManagerService.java
│       ├── SnsService.java
│       └── SqsService.java
├── src/main/resources/
│   ├── application.properties           ← gitignored (create from template)
│   ├── application-template.properties  ← committed (no secrets)
│   └── xray-sampling-rules.json
├── Dockerfile
├── .gitignore
└── README.md
```

---

## 📊 CloudWatch Monitoring

Custom metrics published under namespace **`InsureFlow/Claims`**:

| Metric | Unit | Description |
|---|---|---|
| `ClaimsSubmitted` | COUNT | Total claims submitted |
| `ClaimErrors` | COUNT | Failed claim submissions |
| `UploadSizeBytes` | BYTES | Size of uploaded files |
| `ResponseTimeMs` | MILLISECONDS | API response time |

**Alarm:** `InsureFlow-High-Error-Rate` — triggers SNS alert when `ClaimErrors > 5`

**Dashboard:** `InsureFlow-Dashboard` — real-time metrics visualization

---

## 🔒 Security

- **IAM Roles** — ECS tasks use IAM Task Roles (no hardcoded credentials)
- **Secrets Manager** — DB credentials and API keys stored securely
- **S3** — All buckets private, public access blocked, SSE encryption
- **VPC** — ECS tasks in private subnet, only ALB exposed to internet
- **Security Groups** — ECS only accepts traffic from ALB (port 8080)
- **KMS** — Optional envelope encryption for sensitive data
- **MFA** — Enabled on root and IAM admin user

---

## 💰 Cost Estimate

| Service | Free Tier | Notes |
|---|---|---|
| S3 | 5 GB / month | Well within dev usage |
| SQS | 1M requests / month | Well within dev usage |
| DynamoDB | 25 GB | Well within dev usage |
| Lambda | 1M invocations / month | Well within dev usage |
| SNS | 1M notifications / month | Well within dev usage |
| ECS Fargate | ❌ No free tier | ~$0.01-0.05/hour |
| ALB | ❌ No free tier | ~$0.02/hour |
| Secrets Manager | ❌ No free tier | $0.40/month per secret |

> **Tip:** Delete ECS service and ALB when not in use to avoid charges.

---

## 🗑️ Cleanup

```bash
# Stop ECS service
aws ecs update-service \
  --cluster insureflow-cluster \
  --service insureflow-service \
  --desired-count 0

# Delete ECS service
aws ecs delete-service \
  --cluster insureflow-cluster \
  --service insureflow-service

# Delete ALB (via console or CLI)
aws elbv2 delete-load-balancer \
  --load-balancer-arn YOUR_ALB_ARN

# Delete cluster
aws ecs delete-cluster \
  --cluster insureflow-cluster

# Delete Secrets Manager secret (7-day wait)
aws secretsmanager delete-secret \
  --secret-id insureflow/dev/config \
  --recovery-window-in-days 7
```

---

## 🐛 Troubleshooting

| Issue | Solution |
|---|---|
| `400 Bad Request` on file upload | Use `HttpServletRequest.getPart("file")` not `MultipartFile`. Ensure `spring.servlet.multipart.enabled=true` |
| Properties show `null` | Right-click `src/main/resources` → Mark Directory as → Resources Root |
| ECS task fails to start | Attach `AmazonEC2ContainerRegistryReadOnly` to task role |
| ECS cluster creation fails | Run `aws iam create-service-linked-role --aws-service-name ecs.amazonaws.com` |
| X-Ray CGLIB error | Add `proxyBeanMethods = false` to `@Configuration` on XRayConfig |
| SNS email not received | Check spam folder. Subscription must be confirmed before emails are delivered |
| Lambda not triggering | Check S3 event notification is configured with prefix `claims/` |

---

## 🛠️ Tech Stack

```
Language:       Java 17 (Amazon Corretto)
Framework:      Spring Boot 3.5.14
AWS SDK:        AWS SDK for Java v2 (2.25.0)
Build:          Apache Maven 3.8.1
Container:      Docker (amazoncorretto:17 base image)
Runtime:        AWS ECS Fargate
IaC:            AWS CLI / AWS CDK (Java)
CI/CD:          AWS CodePipeline + CodeBuild + CodeDeploy
```

---

## 📚 Learning Resources

- [AWS SDK for Java v2 Developer Guide](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/)
- [Spring Boot on AWS](https://docs.aws.amazon.com/whitepapers/latest/introduction-devops-aws/spring-boot.html)
- [ECS Fargate Developer Guide](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html)
- [DynamoDB Enhanced Client](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/dynamodb-enhanced-client.html)
- [AWS Well-Architected Framework](https://aws.amazon.com/architecture/well-architected/)

---

## 👤 Author

**Zafar** — Senior Java Tech Lead  
Built during AWS interview preparation — April 2026  
16 AWS services implemented in a single working project

---

## 📄 License

This project is for educational and portfolio purposes.
