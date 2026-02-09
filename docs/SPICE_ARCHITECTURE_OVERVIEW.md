# SPICE Platform - Architectural Overview (UHIS-Dev Branch)

## Executive Summary

The SPICE (Supporting Public health Interventions through the Care Ecosystem) platform is a comprehensive healthcare management system built using a microservices architecture. This document describes the architecture for the **uhis-dev** branch, which is configured for UHIS (Universal Health Information System) deployment. It provides end-to-end healthcare workflows including patient management, clinical assessments, prescriptions, offline data synchronization, FHIR-compliant healthcare data interoperability, and community health worker management with sub-village support.

**Technology Stack:**
- **Language:** Java 21
- **Framework:** Spring Boot 3.2.x
- **Architecture:** Microservices with API Gateway (Nginx)
- **Databases:** PostgreSQL (multiple instances)
- **Caching:** Redis
- **Message Queues:** RabbitMQ, AWS SQS
- **File Storage:** AWS S3
- **Healthcare Standards:** FHIR R4 (HAPI FHIR)
- **Inter-Service Communication:** Spring Cloud OpenFeign

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [System Architecture Diagram](#system-architecture-diagram)
3. [Service Communication Flow](#service-communication-flow)
4. [Database Architecture](#database-architecture)
5. [Service Details](#service-details)
6. [Technology Stack Summary](#technology-stack-summary)
7. [Deployment Architecture](#deployment-architecture)
8. [Data Flow Examples](#data-flow-examples)
9. [Key Features in UHIS-Dev Branch](#key-features-in-uhis-dev-branch)
10. [Security Architecture](#security-architecture)
11. [Scalability & Performance](#scalability--performance)
12. [Monitoring & Observability](#monitoring--observability)

---

## System Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        Web[Web Browser]
        Mobile[Mobile App]
    end

    subgraph "API Gateway"
        Nginx[Nginx Reverse Proxy<br/>Port 80]
    end

    subgraph "Core Services"
        Auth[Auth Service<br/>Port 8089]
        User[User Service<br/>Port 8085]
        Admin[Admin Service<br/>Port 8086]
        Spice[SPICE Service<br/>Port 8087]
    end

    subgraph "FHIR Services"
        FhirMapper[FHIR Mapper<br/>Port 8092]
        FhirServer[FHIR Server<br/>Port 8091]
    end

    subgraph "Supporting Services"
        Notification[Notification Service<br/>Port 8084]
        Offline[Offline Service<br/>Port 8093]
        CFR[CFR Service<br/>Port 8050]
        CQL[CQL Service<br/>Port 8094]
        SpiceConnect[Spice Connect<br/>Port 8095]
    end

    subgraph "Shared Components"
        Common[Common Service<br/>Library]
    end

    subgraph "Data Layer"
        PG1[(PostgreSQL<br/>Core DB)]
        PG2[(PostgreSQL<br/>FHIR DB)]
        PG3[(PostgreSQL<br/>Reporting DB)]
        Redis[(Redis Cache)]
    end

    subgraph "External Services"
        S3[AWS S3<br/>File Storage]
        SQS[AWS SQS<br/>Message Queue]
        RabbitMQ[RabbitMQ<br/>Message Queue]
        Twilio[Twilio SMS]
        SNS[AWS SNS]
        Digimiles[Digimiles SMS]
    end

    Web --> Nginx
    Mobile --> Nginx
    Nginx --> Auth
    Nginx --> User
    Nginx --> Admin
    Nginx --> Spice
    Nginx --> FhirMapper
    Nginx --> FhirServer
    Nginx --> Notification
    Nginx --> Offline
    Nginx --> CFR
    Nginx --> CQL
    Nginx --> SpiceConnect

    Auth --> Common
    User --> Common
    Admin --> Common
    Spice --> Common
    FhirMapper --> Common
    Notification --> Common
    Offline --> Common
    CFR --> Common
    CQL --> Common
    SpiceConnect --> Common

    Spice --> FhirMapper
    Spice --> Notification
    Spice --> Offline
    Admin --> Spice
    User --> FhirMapper
    SpiceConnect --> CFR
    FhirMapper --> FhirServer
    Offline --> Spice

    Auth --> PG1
    User --> PG1
    Admin --> PG1
    Spice --> PG1
    FhirMapper --> PG1
    Notification --> PG1
    Offline --> PG1
    CFR --> PG1
    CFR --> PG3
    FhirServer --> PG2
    SpiceConnect --> PG1

    Auth --> Redis
    User --> Redis
    Admin --> Redis
    Spice --> Redis
    Notification --> Redis
    Offline --> Redis
    CFR --> Redis
    SpiceConnect --> Redis

    Notification --> S3
    Offline --> S3
    Spice --> S3
    CFR --> S3
    SpiceConnect --> S3

    Notification --> SQS
    Notification --> RabbitMQ
    User --> SQS
    User --> RabbitMQ
    Offline --> SQS
    Offline --> RabbitMQ

    Notification --> Twilio
    Notification --> SNS
    Notification --> Digimiles
```

---

## Service Communication Flow

### Overview
Services communicate using Spring Cloud OpenFeign for synchronous REST calls, message queues (RabbitMQ/AWS SQS) for asynchronous processing, and shared Redis cache for session management and distributed locking.

### Basic Communication Pattern

```mermaid
sequenceDiagram
    participant Client
    participant Nginx
    participant AuthService
    participant SpiceService
    participant FhirMapper
    participant FhirServer
    participant NotificationService
    participant OfflineService

    Client->>Nginx: HTTP Request
    Nginx->>AuthService: Authenticate
    AuthService-->>Nginx: JWT Token
    Nginx->>SpiceService: Forward Request (with Token)
    SpiceService->>FhirMapper: Map to FHIR (Feign)
    FhirMapper->>FhirServer: Store FHIR Resource
    FhirServer-->>FhirMapper: FHIR Resource ID
    FhirMapper-->>SpiceService: Mapped Data
    SpiceService->>NotificationService: Send Notification (Feign)
    SpiceService->>OfflineService: Sync Data (Feign)
    SpiceService-->>Nginx: Response
    Nginx-->>Client: HTTP Response
```

---

### Detailed Use Case: Patient Assessment Workflow

**Scenario:** A healthcare worker performs a patient assessment for a patient with hypertension. The assessment includes vital signs, symptoms, examination findings, diagnosis, and prescription.

**Actors:**
- Healthcare Worker (Client)
- Patient (Data Subject)

**Preconditions:**
- Healthcare worker is authenticated
- Patient exists in the system
- Required metadata (symptoms, medications) is configured

**Workflow Steps:**

#### Step 1: Authentication & Authorization

```mermaid
sequenceDiagram
    participant HW as Healthcare Worker
    participant Client as Mobile/Web App
    participant Nginx as API Gateway
    participant Auth as Auth Service
    participant DB as PostgreSQL
    participant Redis as Redis Cache

    HW->>Client: Login Request<br/>(Username + Password)
    Client->>Nginx: POST /auth-service/login
    Nginx->>Auth: Forward Login Request
    Auth->>DB: Validate User Credentials<br/>(Query user table)
    DB-->>Auth: User Data<br/>(User ID, Role, Status)
    Auth->>Auth: Generate JWT Token
    Auth->>Redis: Store Session Token<br/>(TTL: 24 hours)
    Auth-->>Nginx: JWT Token + User Info
    Nginx-->>Client: Authentication Response<br/>(200 OK + Token)
    Client->>Client: Store Token Locally
    Client-->>HW: Login Success
```

**Components:** Healthcare Worker, Client App, API Gateway, Auth Service, PostgreSQL, Redis

---

#### Step 2: Load Assessment Metadata

```mermaid
sequenceDiagram
    participant HW as Healthcare Worker
    participant Client as Mobile/Web App
    participant Nginx as API Gateway
    participant Spice as SPICE Service
    participant Redis as Redis Cache
    participant DB as PostgreSQL

    HW->>Client: Open Assessment Form
    Client->>Nginx: GET /spice-service/metadata/symptoms<br/>(Header: Authorization: Bearer {token})
    Nginx->>Spice: Forward Request<br/>(with JWT Token)
    Spice->>Spice: Validate JWT Token
    Spice->>Redis: Check Cache for Symptoms<br/>(Key: symptoms:metadata)
    
    alt Cache Hit
        Redis-->>Spice: Cached Symptoms Data
    else Cache Miss
        Spice->>DB: Query Symptoms Table<br/>(SELECT * FROM symptom WHERE is_active = true)
        DB-->>Spice: Symptoms Data
        Spice->>Redis: Cache Symptoms<br/>(TTL: 1 hour)
    end
    
    Spice-->>Nginx: Symptoms Metadata<br/>(JSON Array)
    Nginx-->>Client: HTTP 200 OK + Symptoms List
    Client->>Client: Render Assessment Form
    Client-->>HW: Display Assessment Form<br/>(with Symptoms Dropdown)
```

**Components:** Healthcare Worker, Client App, API Gateway, SPICE Service, Redis, PostgreSQL

---

#### Step 3a: Validate & Store Assessment

```mermaid
sequenceDiagram
    participant HW as Healthcare Worker
    participant Client as Mobile/Web App
    participant Nginx as API Gateway
    participant Spice as SPICE Service
    participant DB as PostgreSQL

    HW->>Client: Submit Assessment<br/>(BP: 150/95, Symptoms: Headache,<br/>Examination: Heart Rate 85,<br/>Diagnosis: Hypertension)
    Client->>Nginx: POST /spice-service/assessment/create<br/>(Body: AssessmentDTO + JWT Token)
    Nginx->>Spice: Forward Assessment Request
    Spice->>Spice: Validate JWT Token
    Spice->>Spice: Validate Assessment Data
    Spice->>DB: Begin Transaction
    
    Spice->>DB: INSERT INTO assessment<br/>(patient_id, user_id, assessment_data)
    Spice->>DB: INSERT INTO examination<br/>(assessment_id, examination_type, data)
    Spice->>DB: INSERT INTO presenting_complaints<br/>(assessment_id, complaint_type, data)
    Spice->>DB: INSERT INTO systemic_examinations<br/>(assessment_id, system_type, data)
    Spice->>DB: INSERT INTO diagnosis<br/>(assessment_id, diagnosis_code, name)
    Spice->>DB: INSERT INTO bp_log<br/>(patient_id, systolic, diastolic, date)
    
    DB-->>Spice: Assessment ID: 12345<br/>(All records inserted)
    Spice->>Spice: Assessment Stored Successfully
```

**Components:** Healthcare Worker, Client App, API Gateway, SPICE Service, PostgreSQL

---

#### Step 3b: Create Follow-up if Needed

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant DB as PostgreSQL

    Note over Spice,DB: Follow-up Creation Logic
    Spice->>Spice: Evaluate Diagnosis<br/>(Check if follow-up required)
    Spice->>DB: Check Follow-up Rules<br/>(Based on diagnosis/condition)
    
    alt Follow-up Required
        Spice->>DB: INSERT INTO follow_up<br/>(patient_id, follow_up_date, type, status)<br/>(Next visit: +7 days)
        DB-->>Spice: Follow-up ID: 67890
        Spice->>DB: INSERT INTO call_register<br/>(patient_id, follow_up_id, scheduled_date, type)
        DB-->>Spice: Call Register ID: 11111
        Spice->>Spice: Follow-up Scheduled
    else No Follow-up Needed
        Spice->>Spice: Skip Follow-up Creation
    end
```

**Components:** SPICE Service, PostgreSQL

---

#### Step 3c: Map to FHIR

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant FhirMapper as FHIR Mapper
    participant FhirServer as FHIR Server
    participant FHIR_DB as FHIR Database

    Spice->>FhirMapper: POST /assessment/create<br/>(Feign Client Call)<br/>AssessmentDTO (ID: 12345)
    FhirMapper->>FhirMapper: Map Assessment to FHIR Resources
    
    FhirMapper->>FhirServer: Create Patient Resource<br/>(if patient not in FHIR)
    FhirServer->>FHIR_DB: Store Patient Resource<br/>(hfj_resource table)
    FHIR_DB-->>FhirServer: Patient FHIR ID: Patient/abc123
    FhirServer-->>FhirMapper: Patient Resource Created
    
    FhirMapper->>FhirServer: Create Encounter Resource<br/>(Assessment = Encounter)
    FhirServer->>FHIR_DB: Store Encounter Resource
    FHIR_DB-->>FhirServer: Encounter FHIR ID: Encounter/xyz789
    FhirServer-->>FhirMapper: Encounter Created
    
    FhirMapper->>FhirServer: Create Observation Resources<br/>(BP, Heart Rate, Symptoms)
    loop For Each Observation
        FhirServer->>FHIR_DB: Store Observation Resource
        FHIR_DB-->>FhirServer: Observation ID
    end
    FhirServer-->>FhirMapper: Observations Created
    
    FhirMapper->>FhirServer: Create Condition Resource<br/>(Diagnosis: Hypertension)
    FhirServer->>FHIR_DB: Store Condition Resource
    FHIR_DB-->>FhirServer: Condition FHIR ID: Condition/def456
    FhirServer-->>FhirMapper: Condition Created
    
    FhirMapper-->>Spice: FHIR Mapping Complete<br/>(FHIR IDs returned)
    Spice->>Spice: Update Assessment with FHIR IDs
```

**Components:** SPICE Service, FHIR Mapper, FHIR Server, FHIR Database

---

#### Step 3d: Create Prescription (if medications prescribed)

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant DB as PostgreSQL
    participant S3 as AWS S3
    participant FhirMapper as FHIR Mapper
    participant FhirServer as FHIR Server
    participant FHIR_DB as FHIR Database

    alt Medications Prescribed
        Spice->>DB: INSERT INTO prescription<br/>(patient_id, assessment_id, medication_data)
        DB-->>Spice: Prescription ID: 22222
        
        alt Signature Provided
            Spice->>S3: Upload Prescriber Signature<br/>(Multipart file upload)
            S3-->>Spice: Signature URL<br/>(https://s3.../signature.jpg)
            Spice->>DB: UPDATE prescription<br/>(SET signature_url = ...)
        end
        
        Spice->>FhirMapper: POST /prescription-request/create<br/>(Feign Client)<br/>PrescriptionDTO
        FhirMapper->>FhirMapper: Map Prescription to MedicationRequest
        FhirMapper->>FhirServer: Create MedicationRequest Resource
        FhirServer->>FHIR_DB: Store MedicationRequest
        FHIR_DB-->>FhirServer: MedicationRequest ID
        FhirServer-->>FhirMapper: MedicationRequest Created
        FhirMapper-->>Spice: Prescription Mapped to FHIR
    else No Medications
        Spice->>Spice: Skip Prescription Creation
    end
```

**Components:** SPICE Service, PostgreSQL, AWS S3, FHIR Mapper, FHIR Server, FHIR Database

---

#### Step 3e: Offline Sync Logging

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant Offline as Offline Service
    participant DB as PostgreSQL

    Spice->>Offline: POST /offline-sync/save<br/>(Feign Client Call)<br/>OfflineSyncLogDTO
    Offline->>Offline: Validate Sync Log Data
    Offline->>DB: INSERT INTO offline_sync_log<br/>(sync_type, entity_id, status, request_data)
    DB-->>Offline: Sync Log ID
    Offline->>DB: UPDATE meta_offline_sync<br/>(SET last_sync_date = NOW())
    Offline-->>Spice: Sync Logged Successfully<br/>(200 OK)
```

**Components:** SPICE Service, Offline Service, PostgreSQL

---

#### Step 3f: Send Notifications

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant Notification as Notification Service
    participant DB as PostgreSQL
    participant Redis as Redis Cache

    Spice->>Notification: POST /notification/send<br/>(Feign Client Call)<br/>NotificationDTO<br/>(Email + SMS)
    Notification->>Notification: Validate Notification Data
    Notification->>DB: INSERT INTO notification<br/>(type, recipient, message, status: PENDING)
    DB-->>Notification: Notification ID
    
    Notification->>DB: INSERT INTO outbound_email<br/>(notification_id, recipient, subject, body, status: QUEUED)
    Notification->>DB: INSERT INTO outbound_sms<br/>(notification_id, phone_number, message, status: QUEUED)
    
    Notification->>Redis: Acquire ShedLock<br/>(Key: email-job-lock)
    Notification->>Redis: Acquire ShedLock<br/>(Key: sms-job-lock)
    
    Notification-->>Spice: Notification Queued<br/>(200 OK)
```

**Components:** SPICE Service, Notification Service, PostgreSQL, Redis

---

#### Step 3g: Return Response

```mermaid
sequenceDiagram
    participant Spice as SPICE Service
    participant Nginx as API Gateway
    participant Client as Mobile/Web App
    participant HW as Healthcare Worker

    Spice->>Spice: Commit Transaction<br/>(All database changes)
    Spice->>Spice: Build Response DTO<br/>(Assessment ID, FHIR IDs, Follow-up Date)
    Spice-->>Nginx: Assessment Created Successfully<br/>(HTTP 200 OK)<br/>{assessmentId: 12345,<br/>fhirIds: {...},<br/>followUpDate: "2025-01-15"}
    Nginx-->>Client: HTTP 200 OK + AssessmentDTO
    Client->>Client: Update UI<br/>(Show success message)
    Client-->>HW: Assessment Saved Successfully<br/>✓ Assessment ID: 12345<br/>✓ Follow-up scheduled: Jan 15
```

**Components:** SPICE Service, API Gateway, Client App, Healthcare Worker

---

#### Step 4: Background Processing - Email Notification

```mermaid
sequenceDiagram
    participant Notification as Notification Service
    participant DB as PostgreSQL
    participant Redis as Redis Cache
    participant SMTP as SMTP Server

    Note over Notification,SMTP: Email Scheduler (runs every 59 seconds)
    Notification->>Notification: Trigger Email Scheduler
    Notification->>Redis: Acquire ShedLock<br/>(Key: email-job-lock, TTL: 60s)
    
    alt Lock Acquired
        Notification->>DB: SELECT * FROM outbound_email<br/>WHERE status = 'QUEUED'<br/>ORDER BY created_at LIMIT 100
        DB-->>Notification: Pending Email Records
        
        loop For Each Email
            Notification->>SMTP: Send Email<br/>(To: patient@example.com,<br/>Subject: Assessment Summary,<br/>Body: HTML template)
            SMTP-->>Notification: Email Sent (250 OK)
            Notification->>DB: UPDATE outbound_email<br/>SET status = 'SENT', sent_at = NOW()
        end
        
        Notification->>Redis: Release ShedLock
    else Lock Not Acquired
        Notification->>Notification: Skip (Another instance processing)
    end
```

**Components:** Notification Service, PostgreSQL, Redis, SMTP Server

---

#### Step 4: Background Processing - SMS Notification

```mermaid
sequenceDiagram
    participant Notification as Notification Service
    participant DB as PostgreSQL
    participant Redis as Redis Cache
    participant Twilio as Twilio API
    participant SNS as AWS SNS
    participant Digimiles as Digimiles API

    Note over Notification,Digimiles: SMS Scheduler (runs every 30 seconds)
    Notification->>Notification: Trigger SMS Scheduler
    Notification->>Redis: Acquire ShedLock<br/>(Key: sms-job-lock, TTL: 35s)
    
    alt Lock Acquired
        Notification->>DB: SELECT * FROM outbound_sms<br/>WHERE status = 'QUEUED'<br/>ORDER BY created_at LIMIT 100
        DB-->>Notification: Pending SMS Records
        
        loop For Each SMS
            alt Twilio Enabled
                Notification->>Twilio: Send SMS<br/>(To: +1234567890,<br/>Message: Follow-up reminder)
                Twilio-->>Notification: SMS Sent (SID: SM...)
                Notification->>DB: UPDATE outbound_sms<br/>SET status = 'SENT', sent_at = NOW()
            else AWS SNS Enabled
                Notification->>SNS: Send SMS<br/>(PhoneNumber: +1234567890,<br/>Message: Follow-up reminder)
                SNS-->>Notification: SMS Sent (MessageId: ...)
                Notification->>DB: UPDATE outbound_sms<br/>SET status = 'SENT', sent_at = NOW()
            else Digimiles Enabled
                Notification->>Digimiles: Send SMS<br/>(To: +1234567890,<br/>Message: Follow-up reminder)
                Digimiles-->>Notification: SMS Sent (MessageId: ...)
                Notification->>DB: UPDATE outbound_sms<br/>SET status = 'SENT', sent_at = NOW()
            end
        end
        
        Notification->>Redis: Release ShedLock
    else Lock Not Acquired
        Notification->>Notification: Skip (Another instance processing)
    end
```

**Components:** Notification Service, PostgreSQL, Redis, Twilio API / AWS SNS / Digimiles API

**Post-conditions:**
- Assessment stored in core database
- FHIR resources created in FHIR server
- Follow-up scheduled
- Notifications queued
- Offline sync logged

**Error Handling:**
- If FHIR mapping fails: Assessment still saved, error logged, retry mechanism
- If notification fails: Queued for retry, doesn't block assessment creation
- If offline sync fails: Logged for manual intervention

**Performance Considerations:**
- FHIR mapping is asynchronous (non-blocking)
- Notifications are queued (non-blocking)
- Database transactions ensure data consistency
- Redis caching reduces database load for metadata

---

### Communication Patterns Used

1. **Synchronous REST (Feign):**
   - SPICE Service → FHIR Mapper (assessment creation)
   - SPICE Service → Notification Service (send notification)
   - SPICE Service → Offline Service (sync logging)

2. **Asynchronous Messaging:**
   - Notification Service uses message queues for email/SMS jobs
   - ShedLock ensures distributed job execution

3. **Caching:**
   - Redis for frequently accessed metadata (symptoms, medications)
   - Session token storage

4. **File Storage:**
   - AWS S3 for signatures, documents, consent forms

5. **Database Transactions:**
   - ACID compliance for critical operations
   - Rollback on failures

---

### Why Both AWS SQS and RabbitMQ?

The SPICE platform supports both **AWS SQS** and **RabbitMQ** as message queue options, with the ability to enable one or both simultaneously. This dual-message-queue architecture provides several strategic benefits:

#### 1. **Environment Flexibility**

Different deployment environments can use different message queues based on their infrastructure:

- **Development/Local Environment:**
  - Uses **RabbitMQ** (self-hosted, easy to run locally)
  - No AWS dependencies required
  - Faster local development setup
  - Configuration: `IS_RABBITMQ_SQS_ENABLED=true`, `IS_AWS_SQS_ENABLED=false`

- **Production/Cloud Environment:**
  - Uses **AWS SQS** (managed service, integrated with AWS ecosystem)
  - Leverages AWS IAM for security
  - Auto-scaling and high availability
  - Configuration: `IS_AWS_SQS_ENABLED=true`, `IS_RABBITMQ_SQS_ENABLED=false`

#### 2. **Deployment Model Support**

- **On-Premises Deployments:**
  - RabbitMQ can be deployed on-premises
  - No cloud vendor lock-in
  - Full control over infrastructure

- **Cloud Deployments (AWS EKS/EC2):**
  - AWS SQS integrates seamlessly with AWS services
  - Native AWS IAM authentication
  - Leverages AWS infrastructure (VPC, security groups, etc.)

#### 3. **Migration Path**

The dual support enables smooth migration between message queues:

- **Gradual Migration:**
  - Both queues can be enabled simultaneously during migration
  - Messages sent to both queues for redundancy
  - Validate new queue before fully switching
  - Zero-downtime migration possible

- **Rollback Capability:**
  - Quick rollback to previous queue if issues arise
  - No code changes required, just configuration update

#### 4. **High Availability & Redundancy**

When both are enabled, the system can:
- Send messages to both queues simultaneously
- Provide redundancy if one queue fails
- Enable active-active disaster recovery scenarios

#### 5. **Cost Optimization**

- **Development/Testing:**
  - RabbitMQ (free, self-hosted) reduces AWS costs
  - No per-message charges during development

- **Production:**
  - AWS SQS pay-per-use model
  - No infrastructure management overhead
  - Automatic scaling based on load

#### 6. **Feature Differences**

| Feature | RabbitMQ | AWS SQS |
|---------|----------|---------|
| **Deployment** | Self-hosted | Fully managed |
| **Setup Complexity** | Medium (requires infrastructure) | Low (configuration only) |
| **Message Ordering** | Native support | FIFO queues available |
| **Message Routing** | Advanced (exchanges, routing keys) | Simple (queue-based) |
| **Dead Letter Queue** | Built-in | Supported |
| **Message Visibility** | Immediate | Configurable visibility timeout |
| **Throughput** | High (depends on infrastructure) | Very high (AWS managed) |
| **Monitoring** | Requires external tools | CloudWatch integration |
| **Cost** | Infrastructure costs | Pay-per-use |
| **Vendor Lock-in** | None | AWS-specific |

#### 7. **Implementation Details**

The platform uses **feature flags** to control queue selection:

```java
// ProducerService.java - Both can be enabled simultaneously
if(isAwsSqsEnabled) {
    sqsTemplate.send(...);  // Send to AWS SQS
}
if(isRabbitMqSqsEnabled) {
    streamBridge.send(...);  // Send to RabbitMQ
}
```

**Configuration:**
- `IS_AWS_SQS_ENABLED` - Enable/disable AWS SQS
- `IS_RABBITMQ_SQS_ENABLED` - Enable/disable RabbitMQ
- Both can be `true` simultaneously for redundancy

**Conditional Bean Loading:**
- AWS SQS beans are conditionally loaded only when enabled
- RabbitMQ configuration is always available but inactive when disabled
- No performance impact when a queue is disabled

#### 8. **Use Cases by Service**

- **Offline Service:**
  - Uses queues for offline sync job processing
  - Supports both queues for flexibility

- **User Service:**
  - Uses queues for outbound communication
  - Message routing for notifications

- **Notification Service:**
  - Background job processing
  - Email/SMS queue management

#### **Recommendation**

- **Development:** Use RabbitMQ (easier local setup)
- **Production (AWS):** Use AWS SQS (managed service, better integration)
- **Production (On-Premises):** Use RabbitMQ (no cloud dependencies)
- **Migration Period:** Enable both temporarily for validation

---

## Database Architecture

### Database Distribution Overview

The SPICE platform uses three main database instances:

1. **Core Database (PostgreSQL)** - Shared by most services for operational data
2. **FHIR Database (PostgreSQL)** - Dedicated to FHIR Server for healthcare resources
3. **Reporting Database (PostgreSQL)** - Used by CFR Service for reporting and analytics

```mermaid
erDiagram
    CORE_DATABASE ||--o{ USER_SERVICE : uses
    CORE_DATABASE ||--o{ SPICE_SERVICE : uses
    CORE_DATABASE ||--o{ ADMIN_SERVICE : uses
    CORE_DATABASE ||--o{ FHIR_MAPPER : uses
    CORE_DATABASE ||--o{ NOTIFICATION_SERVICE : uses
    CORE_DATABASE ||--o{ OFFLINE_SERVICE : uses
    CORE_DATABASE ||--o{ CFR_SERVICE : uses
    
    FHIR_DATABASE ||--o{ FHIR_SERVER : uses
    
    REPORTING_DATABASE ||--o{ CFR_SERVICE : uses
```

---

### Tables by Service

#### 1. User Service Tables (Core Database)

**User & Organization Management:**
- `user` - User accounts and profiles
- `role` - System roles and permissions
- `user_role` - User-role assignments
- `user_organization` - User-organization relationships
- `organization` - Organization hierarchy
- `user_terms_and_conditions` - User agreement tracking

**Geographic Hierarchy:**
- `country` - Country information
- `district` - District/region data
- `chiefdom` - Chiefdom/sub-district data
- `sub_district` - Sub-district information
- `village` - Village information
- `sub_village` - Sub-village information (new - child of village)
- `health_facility` - Health facility details
- `timezone` - Timezone configurations
- `culture` - Cultural settings
- `culture_values` - Culture-specific values

**Metadata & Configuration:**
- `meta` - System metadata
- `meta_data` - Extended metadata (includes SS prefix metadata SS01-SS50)
- `meta_code_details` - Code mappings for FHIR
- `form_meta` - Form definitions
- `form_meta_ui` - Form UI components (JSONB)
- `clinical_workflow` - Clinical workflow definitions
- `model_questions` - Dynamic form questions
- `model_answers` - Question answer options
- `menu` - Application menu structure
- `side_menu` - Side navigation menu
- `category` - Data categorization
- `customized_module` - Custom workflow modules

**Medication & Medical Data:**
- `medication` - Medication catalog
- `classification` - Medication classifications
- `brand` - Medication brands
- `dosage_form` - Dosage form types
- `dosage_frequency` - Frequency configurations
- `frequency` - Frequency options
- `frequency_type` - Frequency type definitions
- `unit` - Measurement units

**Symptoms & Conditions:**
- `symptom` - Symptom definitions
- `disease_category` - Disease categories
- `disease_condition` - Disease conditions
- `presenting_complaints` - General presenting complaints
- `presenting_complaints_anc` - ANC-specific complaints
- `complication` - Medical complications
- `reason` - Reason codes

**Programs & Settings:**
- `program` - Healthcare programs
- `device_details` - Device information
- `designation` - User designations
- `report_user_organization` - Reporting user assignments

---

#### 2. SPICE Service Tables (Core Database)

**Patient Management:**
- `patient` - Patient demographics and information
- `household` - Household information
- `household_member` - Household member relationships
- `household_member_link` - Member linking data
- `patient_status` - Patient status tracking
- `patient_transfer` - Patient transfer records

**Clinical Workflows:**
- `assessment` - Patient assessments
- `screening` - Screening records
- `medical_review` - Medical review records
- `examination` - Examination data
- `examination_qa` - Examination Q&A
- `physical_examination` - Physical examination findings
- `systemic_examinations` - Systemic examination data
- `presenting_complaints` - Patient complaints
- `obstetric_examination` - Obstetric examination data
- `pregnancy_history` - Pregnancy history records

**Diagnosis & Treatment:**
- `diagnosis` - Diagnosis records
- `comorbidity` - Comorbidity information
- `prescription` - Medication prescriptions
- `current_medication` - Current medications
- `medical_compliance` - Medication compliance tracking
- `medical_supplies` - Medical supplies inventory

**Vital Signs & Monitoring:**
- `bp_log` - Blood pressure readings
- `glucose_log` - Blood glucose readings
- `graph_data` - Trend graph data

**Follow-up & Care:**
- `follow_up` - Follow-up scheduling
- `call_register` - Call/appointment register
- `call_register_detail` - Call attempt details
- `counselled_on` - Counselling records

**Lifestyle & Health:**
- `nutrition_lifestyle` - Nutrition and lifestyle data
- `lifestyle` - Lifestyle information
- `complaints` - Patient complaints

**Customization:**
- `customized_module` - Custom workflow modules
- `insulin_dose_calculator` - Insulin dose calculation metadata
- `risk_algorithm` - Risk calculation algorithms
- `wgs_data` - WGS (World Health Organization Growth Standards) data

**Messaging:**
- `message` - System messages

---

#### 3. Admin Service Tables (Core Database)

**Geographic Hierarchy Management:**
- `village` - Village management (shared with User Service)
- `sub_village` - Sub-village management (new)
  - Sub-village CRUD operations
  - Automatic code generation (V001, V002, etc.)
  - Parent village reference (village_id)
  - Hierarchical relationships (country_id, district_id, chiefdom_id)

**Community Health Worker Management:**
- `shasthya_shebika` - Shasthya Shebika (SS) entities (new)
  - SS assigned to Shastiya Kormi (SK) users
  - SS ID (SS01-SS50 from metadata)
  - SS name and phone number
  - One-to-many relationship with sub-villages
- `ss_sub_village` - SS to Sub-Village junction table (new)
  - Links SS to assigned sub-villages
  - Enforces one-to-one constraint: one sub-village = one SS
  - Partial unique index ensures constraint at database level

**Administrative Data:**
- `category` - Data categories
- `meta` - System metadata (shared with User Service)
- `meta_data` - Extended metadata including SS prefix (SS01-SS50)
- `form_meta` - Form metadata (shared with User Service)
- `clinical_workflow` - Workflow definitions (shared with User Service)

**Related Documentation:**
- See `user-service/docs/design/SUB_VILLAGE_IMPLEMENTATION_SUMMARY.md` for sub-village implementation details
- See `user-service/docs/design/SHASTHYA_SHEBIKA_SS_ASSIGNMENT_SUMMARY.md` for SS assignment implementation details

---

#### 4. FHIR Mapper Service Tables (Core Database)

**Mapping & Reference:**
- `meta_code_details` - FHIR code mappings (shared with User Service)
- `patient` - Patient data (reads from SPICE Service tables)
- `assessment` - Assessment data (reads from SPICE Service tables)
- `prescription` - Prescription data (reads from SPICE Service tables)

*Note: FHIR Mapper primarily reads from SPICE Service tables and creates FHIR resources in FHIR Server database.*

---

#### 5. Notification Service Tables (Core Database)

**Notification Management:**
- `notification` - Notification records
- `outbound_sms` - Outbound SMS records
- `outbound_email` - Outbound email records
- `shedlock` - Distributed lock table (for scheduled jobs)

---

#### 6. Offline Service Tables (Core Database)

**Offline Sync:**
- `offline_sync_log` - Offline synchronization logs
- `meta_offline_sync` - Offline sync metadata
- `patient` - Patient data (reads/writes)
- `assessment` - Assessment data (reads/writes)
- `prescription` - Prescription data (reads/writes)

*Note: Offline Service shares patient and clinical data tables with SPICE Service.*

---

#### 7. CFR Service Tables

**Core Database:**
- `health_facility` - Health facility data (shared with User Service)
- `user` - User data (shared with User Service)
- Form-related metadata tables (shared with User Service)

**Reporting Database:**
- `health_facility_report_log` - Health facility report generation logs
- `user_report_log` - User report generation logs
- `khis_values` - Kenya Health Information System values

---

#### 8. FHIR Server Tables (FHIR Database)

**FHIR Resource Storage:**
- `hfj_resource` - FHIR resources (all resource types)
- `hfj_res_ver` - Resource versions
- `hfj_res_tag` - Resource tags
- `hfj_res_rev` - Resource revisions
- `hfj_res_link` - Resource links/references
- `hfj_res_param_present` - Search parameter presence
- `hfj_res_ver_prov` - Resource version provenance

**FHIR Search & Indexing:**
- `hfj_search` - Search records
- `hfj_search_result` - Search results
- `hfj_search_include` - Search includes
- `hfj_spidx_string` - String search index
- `hfj_spidx_token` - Token search index
- `hfj_spidx_date` - Date search index
- `hfj_spidx_number` - Number search index
- `hfj_spidx_quantity` - Quantity search index
- `hfj_spidx_coords` - Coordinate search index
- `hfj_spidx_uri` - URI search index
- `hfj_idx_cmp_string_uniq` - Composite string index
- `hfj_idx_cmb_tok_nu` - Composite token/number index

**FHIR Subscriptions:**
- `hfj_subscription_stats` - Subscription statistics
- `hfj_tag_def` - Tag definitions

**FHIR MDM (Master Data Management):**
- `mpi_link` - Master Patient Index links
- `mpi_link_aud` - MPI audit trail

**FHIR Batch & Export:**
- `hfj_blk_export_job` - Bulk export jobs
- `hfj_blk_export_collection` - Export collections
- `hfj_blk_export_colfile` - Export collection files
- `hfj_blk_import_job` - Bulk import jobs
- `hfj_blk_import_jobfile` - Import job files
- `hfj_res_reindex_job` - Reindex jobs

**FHIR Binary Storage:**
- `hfj_binary_storage_blob` - Binary attachments

**FHIR Partitions:**
- `hfj_partition` - Database partitions

**FHIR History:**
- `hfj_revinfo` - Revision information
- `hfj_history_tag` - History tags

**FHIR Implementation Guides:**
- `npm_package` - NPM packages (IGs)
- `npm_package_ver` - Package versions

**FHIR Forced IDs:**
- `hfj_forced_id` - Client-assigned IDs

**FHIR Batch2:**
- `bt2_job_instance` - Batch2 job instances
- `bt2_work_chunk` - Batch2 work chunks

---

### Core Database Schema (Key Relationships)

*The following ER diagram illustrates key relationships between tables across services. Note that tables are grouped by their primary service, but many tables are shared or accessed by multiple services.*

```mermaid
erDiagram
    ORGANIZATION ||--o{ USER_ORGANIZATION : "has many"
    USER ||--o{ USER_ORGANIZATION : "belongs to"
    USER ||--o{ USER_ROLE : "has"
    ROLE ||--o{ USER_ROLE : "assigned to"
    COUNTRY ||--o{ USER : "belongs to"
    COUNTRY ||--o{ DISTRICT : "has"
    DISTRICT ||--o{ CHIEFDOM : "has"
    CHIEFDOM ||--o{ VILLAGE : "has"
    VILLAGE ||--o{ SUB_VILLAGE : "has"
    CHIEFDOM ||--o{ HEALTH_FACILITY : "has"
    HEALTH_FACILITY ||--o{ USER_ORGANIZATION : "located at"
    
    USER ||--o{ SHASTHYA_SHEBIKA : "assigned to"
    SHASTHYA_SHEBIKA ||--o{ SS_SUB_VILLAGE : "has"
    SUB_VILLAGE ||--|| SS_SUB_VILLAGE : "assigned to"
    META_DATA ||--o{ SHASTHYA_SHEBIKA : "provides ss_id"
    
    PATIENT ||--o{ ASSESSMENT : "has"
    PATIENT ||--o{ SCREENING : "has"
    PATIENT ||--o{ PRESCRIPTION : "has"
    PATIENT ||--o{ FOLLOW_UP : "has"
    PATIENT ||--o{ MEDICAL_REVIEW : "has"
    PATIENT ||--o{ HOUSEHOLD_MEMBER : "belongs to"
    
    HOUSEHOLD ||--o{ HOUSEHOLD_MEMBER : "has"
    
    ASSESSMENT ||--o{ PRESCRIPTION : "triggers"
    ASSESSMENT ||--o{ EXAMINATION : "contains"
    ASSESSMENT ||--o{ PRESENTING_COMPLAINTS : "has"
    ASSESSMENT ||--o{ SYSTEMIC_EXAMINATIONS : "has"
    ASSESSMENT ||--o{ DIAGNOSIS : "has"
    ASSESSMENT ||--o{ COMORBIDITY : "has"
    SCREENING ||--o{ ASSESSMENT : "triggers"
    FOLLOW_UP ||--o{ CALL_REGISTER : "creates"
    CALL_REGISTER ||--o{ CALL_REGISTER_DETAIL : "has"
    PATIENT ||--o{ PREGNANCY_HISTORY : "has"
    PATIENT ||--o{ OBSTETRIC_EXAMINATION : "has"
    PATIENT ||--o{ MEDICAL_REVIEW : "has"
    PATIENT ||--o{ CURRENT_MEDICATION : "has"
    PATIENT ||--o{ MEDICAL_COMPLIANCE : "has"
    PATIENT ||--o{ NUTRITION_LIFESTYLE : "has"
    PATIENT ||--o{ LIFESTYLE : "has"
    PATIENT ||--o{ PHYSICAL_EXAMINATION : "has"
    
    MEDICATION ||--o{ PRESCRIPTION : "prescribed in"
    SYMPTOM ||--o{ ASSESSMENT : "recorded in"
    META ||--o{ FORM_META : "defines"
    CLINICAL_WORKFLOW ||--o{ FORM_META : "uses"
    EXAMINATION ||--o{ EXAMINATION_QA : "has"
    
    ORGANIZATION {
        bigint id PK
        string name
        bigint parent_organization_id FK
        boolean is_active
        boolean is_deleted
    }
    
    USER {
        bigint id PK
        string username
        string password
        string first_name
        string last_name
        string phone_number
        bigint country_id FK
        bigint timezone_id FK
        string fhir_id
        boolean is_active
    }
    
    ROLE {
        bigint id PK
        string name
        string level
        string display_name
    }
    
    COUNTRY {
        bigint id PK
        string name
        string phone_number_code
        string region_code
    }
    
    HEALTH_FACILITY {
        bigint id PK
        string name
        bigint chiefdom_id FK
        string type
    }
    
    VILLAGE {
        bigint id PK
        string name
        string code
        bigint chiefdom_id FK
        bigint country_id FK
        bigint district_id FK
    }
    
    SUB_VILLAGE {
        bigint id PK
        string name
        string code
        bigint village_id FK
        bigint country_id FK
        bigint district_id FK
        bigint chiefdom_id FK
        boolean is_active
        boolean is_deleted
    }
    
    SHASTHYA_SHEBIKA {
        bigint id PK
        string name
        string phone_number
        string ss_id "SS01-SS50"
        bigint shasthya_kormi_id FK
        boolean is_active
        boolean is_deleted
    }
    
    SS_SUB_VILLAGE {
        bigint id PK
        bigint shasthya_shebika_id FK
        bigint sub_village_id FK "UNIQUE"
        boolean is_active
        boolean is_deleted
    }
    
    META_DATA {
        bigint id PK
        string name "SS01-SS50"
        string type "Shasthya Shebika Prefix"
        int display_order
    }
    
    PATIENT {
        bigint id PK
        string first_name
        string last_name
        string phone_number
        date date_of_birth
        string gender
        bigint country_id FK
        string fhir_id
        boolean is_active
    }
    
    ASSESSMENT {
        bigint id PK
        bigint patient_id FK
        bigint user_id FK
        jsonb assessment_data
        timestamp created_at
    }
    
    SCREENING {
        bigint id PK
        bigint patient_id FK
        string screening_type
        jsonb screening_data
        timestamp created_at
    }
    
    PRESCRIPTION {
        bigint id PK
        bigint patient_id FK
        bigint assessment_id FK
        jsonb medication_data
        string signature_url
        timestamp created_at
    }
    
    FOLLOW_UP {
        bigint id PK
        bigint patient_id FK
        date follow_up_date
        string follow_up_type
        string status
    }
    
    MEDICATION {
        bigint id PK
        string name
        bigint classification_id FK
        bigint brand_id FK
        jsonb codes
    }
    
    META {
        bigint id PK
        string name
        string type
        jsonb display_values
        string workflow
    }
    
    CLINICAL_WORKFLOW {
        bigint id PK
        string name
        string workflow_type
        jsonb workflow_data
        bigint country_id FK
    }
    
    EXAMINATION {
        bigint id PK
        bigint assessment_id FK
        string examination_type
        jsonb examination_data
        timestamp created_at
    }
    
    EXAMINATION_QA {
        bigint id PK
        bigint examination_id FK
        string question
        string answer
        jsonb display_values
    }
    
    PRESENTING_COMPLAINTS {
        bigint id PK
        bigint assessment_id FK
        string complaint_type
        jsonb complaint_data
    }
    
    SYSTEMIC_EXAMINATIONS {
        bigint id PK
        bigint assessment_id FK
        string system_type
        jsonb examination_data
    }
    
    OBSTETRIC_EXAMINATION {
        bigint id PK
        bigint patient_id FK
        jsonb examination_data
        timestamp created_at
    }
    
    PREGNANCY_HISTORY {
        bigint id PK
        bigint patient_id FK
        jsonb history_data
        timestamp created_at
    }
    
    CALL_REGISTER {
        bigint id PK
        bigint patient_id FK
        bigint follow_up_id FK
        date scheduled_date
        string appointment_type
        string status
        timestamp created_at
    }
    
    CALL_REGISTER_DETAIL {
        bigint id PK
        bigint call_register_id FK
        date call_date
        string call_status
        string call_attempt
        jsonb call_details
    }
    
    MEDICAL_REVIEW {
        bigint id PK
        bigint patient_id FK
        string review_type
        jsonb review_data
        timestamp created_at
    }
    
    DIAGNOSIS {
        bigint id PK
        bigint assessment_id FK
        string diagnosis_code
        string diagnosis_name
        jsonb diagnosis_data
    }
    
    COMORBIDITY {
        bigint id PK
        bigint assessment_id FK
        string comorbidity_type
        jsonb comorbidity_data
    }
    
    CURRENT_MEDICATION {
        bigint id PK
        bigint patient_id FK
        bigint medication_id FK
        jsonb medication_details
        timestamp started_date
    }
    
    MEDICAL_COMPLIANCE {
        bigint id PK
        bigint patient_id FK
        string compliance_type
        jsonb compliance_data
        timestamp recorded_at
    }
    
    NUTRITION_LIFESTYLE {
        bigint id PK
        bigint patient_id FK
        jsonb nutrition_data
        timestamp recorded_at
    }
    
    LIFESTYLE {
        bigint id PK
        bigint patient_id FK
        string lifestyle_type
        jsonb lifestyle_data
    }
    
    PHYSICAL_EXAMINATION {
        bigint id PK
        bigint patient_id FK
        jsonb examination_data
        timestamp created_at
    }
    
    COUNSELLED_ON {
        bigint id PK
        bigint assessment_id FK
        string counselling_type
        jsonb counselling_data
    }
    
    PATIENT_STATUS {
        bigint id PK
        bigint patient_id FK
        string status_type
        string status_value
        timestamp updated_at
    }
    
    MEDICAL_SUPPLIES {
        bigint id PK
        string supply_name
        string supply_type
        jsonb supply_data
    }
    
    CUSTOMIZED_MODULE {
        bigint id PK
        bigint patient_id FK
        string module_type
        string workflow_type
        jsonb module_data
    }
    
    GRAPH_DATA {
        bigint id PK
        bigint patient_id FK
        string graph_type
        jsonb graph_data
        timestamp created_at
    }
    
    INSULIN_DOSE_CALCULATOR {
        bigint id PK
        string calculator_type
        jsonb calculator_data
    }
```

---

### Database Usage Summary by Service

| Service | Primary Database | Table Count (Approx.) | Key Tables |
|---------|-----------------|----------------------|------------|
| **User Service** | Core Database | ~40+ | `user`, `role`, `organization`, `country`, `health_facility`, `village`, `meta`, `symptom`, `medication`, `clinical_workflow` |
| **SPICE Service** | Core Database | ~30+ | `patient`, `assessment`, `screening`, `prescription`, `follow_up`, `examination`, `diagnosis`, `bp_log`, `glucose_log` |
| **Admin Service** | Core Database | ~10+ | `category`, `meta` (shared), `form_meta` (shared), `sub_village`, `shasthya_shebika`, `ss_sub_village`, `meta_data` |
| **FHIR Mapper** | Core Database (read) | N/A | Reads from SPICE Service tables, creates FHIR resources |
| **Notification Service** | Core Database | ~4+ | `notification`, `outbound_sms`, `outbound_email`, `shedlock` |
| **Offline Service** | Core Database | ~3+ | `offline_sync_log`, `meta_offline_sync` + shared patient/clinical tables |
| **CFR Service** | Core Database + Reporting DB | ~5+ | Core: shared tables; Reporting: `health_facility_report_log`, `user_report_log`, `khis_values` |
| **FHIR Server** | FHIR Database | ~30+ | `hfj_resource`, `hfj_res_ver`, `hfj_search`, `hfj_spidx_*`, `mpi_link` |
| **CQL Service** | Core Database (read) | N/A | Reads patient/assessment data for CQL evaluation |

**Notes:**
- Most services share the **Core Database** but access different table sets
- **FHIR Server** has its own dedicated database for FHIR resources
- **CFR Service** uses both Core and Reporting databases
- Some tables are shared across services (e.g., `patient`, `user`, `meta`)
- Services use database-level permissions and application-level access control

---

## Service Details

### 1. Common Service
**Type:** Shared Library (JAR)  
**Port:** N/A (Library)  
**Purpose:** Provides shared components, utilities, and DTOs used across all microservices.

#### Key Features:
- **Authentication & Security:**
  - JWT token validation and authentication filters
  - Spring Security integration
  - Role-based access control utilities
  
- **Common Components:**
  - Base entities and DTOs
  - Generic CRUD controllers and services
  - Audit trail support
  - Exception handling framework
  - Message validation utilities
  
- **Infrastructure:**
  - Redis integration for caching
  - Database connection utilities
  - Event listeners
  - Logging utilities
  - ModelMapper integration

#### Dependencies:
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- Redis (Jedis)
- JWT (jjwt)
- Lombok
- ModelMapper

---

### 2. User Service
**Type:** Microservice  
**Port:** 8085  
**Purpose:** Manages users, organizations, and administrative data.

#### Key Features:
- **User Management:**
  - User CRUD operations
  - User authentication and authorization
  - Password reset and management
  - User profile management
  - Multi-tenant support
  
- **Organization Management:**
  - Organization hierarchy (parent-child relationships)
  - Health facility management
  - Geographic hierarchy (Country → District → Chiefdom → Village → Sub Village)
  - User-organization assignments
  - Sub-village management and code generation
  
- **Metadata Management:**
  - Clinical workflows configuration
  - Form metadata (UI components)
  - Model questions and answers
  - Culture values
  - Menu configurations
  - Static data (symptoms, medications, classifications)
  
- **Program Management:**
  - Healthcare program definitions
  - Program-country associations

#### Database Tables:
- `user`, `role`, `user_role`, `user_organization`
- `organization`, `health_facility`, `country`, `district`, `chiefdom`, `village`, `sub_village`
- `clinical_workflow`, `form_meta_ui`, `model_questions`, `model_answers`
- `meta`, `meta_data`, `symptom`, `medication`, `classification`, `brand`, `dosage_form`
- `program`, `culture_values`, `menu`

#### Integrations:
- Auth Service (authentication)
- FHIR Mapper (FHIR resource creation)
- Notification Service (user notifications)
- Redis (caching)
- RabbitMQ/AWS SQS (messaging)
- Superset (dashboard integration)

---

### 3. Auth Service
**Type:** Microservice  
**Port:** 8089  
**Purpose:** Handles authentication and authorization.

#### Key Features:
- **Authentication:**
  - User login/logout
  - JWT token generation and validation
  - Token refresh mechanisms
  - Session management
  
- **Authorization:**
  - Role-based access control
  - Permission management
  - API access control

#### Integrations:
- User Service (user validation)
- Redis (token storage)
- Common Service (shared security components)

---

### 4. SPICE Service
**Type:** Microservice  
**Port:** 8087  
**Purpose:** Core healthcare service managing patient care workflows.

#### Key Features:
- **Patient Management:**
  - Patient registration
  - Patient profile management
  - Patient search and retrieval
  - Household and household member management
  
- **Clinical Workflows:**
  - Assessment management (general, NCD, ICCM, ANC, PNC)
  - Screening operations
  - Medical review workflows
  - Prescription management
  - Follow-up tracking
  
- **Healthcare Data:**
  - Vital signs recording (BP, BG, etc.)
  - Symptom tracking
  - Examination data
  - Pregnancy history
  - Obstetric examinations
  
- **Prescription Management:**
  - Medication prescriptions
  - Signature management
  - Prescription history
  - Medication compliance tracking
  
- **Static Data Management:**
  - User static data API with sub-village support
  - Shasthya Shebika data integration for SK users
  - Sub-village data in array format (can be filtered/grouped by villageId)
  - Role-based data filtering (SS data for SHASTIYA_KORMI role)

#### Database Tables:
- **Patient Management:**
  - `patient`, `household`, `household_member`, `household_member_link`
  
- **Clinical Workflows:**
  - `assessment`, `screening`, `medical_review`
  - `examination`, `examination_qa`
  - `presenting_complaints`, `presenting_complaints_anc`
  - `systemic_examinations`, `physical_examination`
  - `obstetric_examination`, `pregnancy_history`
  
- **Diagnosis & Treatment:**
  - `diagnosis`, `comorbidity`
  - `prescription`, `current_medication`
  - `medical_compliance`, `medical_supplies`
  
- **Follow-up & Care:**
  - `follow_up`, `call_register`, `call_register_detail`
  - `patient_status`, `counselled_on`
  
- **Lifestyle & Health:**
  - `nutrition_lifestyle`, `lifestyle`
  - `complaints`, `graph_data`
  
- **Customization:**
  - `customized_module`, `insulin_dose_calculator`

#### Integrations:
- FHIR Mapper (FHIR resource mapping)
- Notification Service (patient notifications)
- Offline Service (data synchronization)
- Admin Service (metadata, sub-village data, SS data)
- AWS S3 (signature storage)
- Common Service (shared entities and DTOs)

---

### 5. Admin Service
**Type:** Microservice  
**Port:** 8086  
**Purpose:** Administrative operations and metadata management.

#### Key Features:
- **Metadata Management:**
  - Category management
  - Static data configuration
  - Form configurations
  - Workflow definitions
  
- **Geographic Hierarchy Management:**
  - Village management
  - **Sub-village management** (new)
    - Sub-village CRUD operations
    - Automatic sub-village code generation (V001, V002, etc.)
    - Sub-village assignment to villages
    - Excel upload/download with sub-village support
    - Region details API with sub-village data
  
- **Community Health Worker Management:**
  - **Shasthya Shebika (SS) management** (new)
    - SS entity CRUD operations
    - SS assignment to Shastiya Kormi (SK) users
    - Sub-village assignment to SS
    - One-to-many relationship: One SS → Multiple sub-villages
    - One-to-one constraint: One sub-village → One SS
    - SS ID metadata management (SS01-SS50)
  
- **Administrative Operations:**
  - System configuration
  - Data management utilities
  - Bulk operations
  - Here Maps integration
  - Excel file processing for geographic data

#### Database Tables:
- `category`, `meta` (shared with User Service), `form_meta` (shared)
- `village`, `sub_village` (new)
- `shasthya_shebika` (new), `ss_sub_village` (new)
- `meta_data` (for SS prefix metadata)

#### Integrations:
- SPICE Service (metadata access, SS data for static data API)
- User Service (user management)
- FHIR Mapper (FHIR operations)
- Common Service (shared entities and DTOs)

#### Related Documentation:
- See `user-service/docs/design/SUB_VILLAGE_IMPLEMENTATION_SUMMARY.md` for sub-village implementation details
- See `user-service/docs/design/SHASTHYA_SHEBIKA_SS_ASSIGNMENT_SUMMARY.md` for SS assignment implementation details

---

### 6. FHIR Mapper Service
**Type:** Microservice  
**Port:** 8092  
**Purpose:** Maps internal data models to/from FHIR R4 resources.

#### Key Features:
- **FHIR Mapping:**
  - Patient resource mapping
  - Observation resource mapping
  - Condition resource mapping
  - Medication resource mapping
  - Encounter resource mapping
  - Medical review to FHIR mapping
  
- **Data Transformation:**
  - Internal model → FHIR R4 conversion
  - FHIR R4 → Internal model conversion
  - Validation and error handling
  
- **Clinical Data Mapping:**
  - Assessment to FHIR mapping
  - Screening to FHIR mapping
  - Prescription to FHIR mapping
  - Intensification algorithm support
  - Insulin dose calculation
  - TB confirmation lab test mapping
  - Viral test interval configuration

#### Supported FHIR Resources:
- Patient
- Observation
- Condition
- MedicationRequest
- Encounter
- Procedure
- DiagnosticReport

#### Integrations:
- FHIR Server (FHIR resource storage)
- SPICE Service (patient data)
- User Service (user data)
- CQL Service (clinical decision support)

---

### 7. FHIR Server
**Type:** Microservice  
**Port:** 8091 (configurable via `FHIR_SERVER_PORT`)  
**Purpose:** HAPI FHIR JPA Server for FHIR-compliant healthcare data storage and retrieval.

#### Key Features:
- **FHIR Compliance:**
  - FHIR R4 standard implementation
  - RESTful FHIR API
  - Resource storage and retrieval
  - Search capabilities
  - Validation
  
- **Advanced Features:**
  - Subscriptions (REST Hook, Email, WebSocket)
  - Clinical Reasoning (CQL support)
  - MDM (EMPI) - Enterprise Master Patient Index (configurable)
  - Elasticsearch integration (optional)
  - LastN operation support
  - OpenAPI documentation enabled

#### Database:
- Dedicated PostgreSQL database for FHIR resources
- HAPI FHIR JPA schema

#### Integrations:
- FHIR Mapper (resource creation/updates)
- External FHIR clients

---

### 8. Notification Service
**Type:** Microservice  
**Port:** 8084  
**Purpose:** Handles all types of notifications (email, SMS, in-app).

#### Key Features:
- **Email Notifications:**
  - SMTP-based email sending
  - HTML email templates (Thymeleaf)
  - Email attachments
  - Scheduled email jobs
  
- **SMS Notifications:**
  - Multi-provider support:
    - Twilio
    - AWS SNS
    - Digimiles (Sierra Leone specific)
  - SMS scheduling
  - Delivery status tracking
  
- **In-App Notifications:**
  - WebSocket support
  - Real-time notifications
  - Notification history

#### Scheduled Jobs:
- Email scheduler (every 59 seconds)
- SMS scheduler (every 30 seconds)
- Uses ShedLock for distributed locking

#### Integrations:
- SMTP server
- Twilio API
- AWS SNS
- Digimiles API (Sierra Leone SMS provider)
- Redis (caching and locking)
- PostgreSQL (notification logs)

---

### 9. Offline Service
**Type:** Microservice  
**Port:** 8093  
**Purpose:** Handles offline data synchronization for low-connectivity areas.

#### Key Features:
- **Offline Synchronization:**
  - Data sync between offline devices and central system
  - Conflict resolution
  - Batch processing
  - Sync status tracking
  - Offline sync logs
  
- **File Management:**
  - Secure file upload/download
  - Signature management
  - Consent form handling
  - File compression/decompression
  
- **Smart ANC Support:**
  - Antenatal care offline workflows
  - ANC-specific data synchronization

#### Integrations:
- SPICE Service (patient data)
- Admin Service (metadata)
- CQL Service (clinical quality language)
- Auth Service (authentication)
- AWS S3 (file storage)
- AWS SQS/RabbitMQ (message queuing)

---

### 10. CFR Service (Community Facility Registry)
**Type:** Microservice  
**Port:** 8050  
**Purpose:** Manages community health facility registries, reporting, and analytics.

#### Key Features:
- **Form Management:**
  - Clinical form storage and retrieval
  - Form versioning
  - Form metadata management
  
- **Reporting:**
  - Health facility report generation
  - User report logs
  - KHIS (Kenya Health Information System) integration
  - Report job status tracking
  
- **File Management:**
  - Excel file processing (Apache POI)
  - S3 integration for form storage
  - Multiple S3 folder structures (HF1, HF2, HF3, HF4)

#### Databases:
- Core database (form metadata)
- Reporting database (report logs, KHIS values)

#### Integrations:
- FHIR Server (FHIR resources)
- AWS S3 (form storage)
- Auth Service (authentication)
- Admin Service (administrative operations)
- Redis (caching)
- Trino JDBC (analytics)

---

### 11. CQL Service (Clinical Quality Language)
**Type:** Microservice  
**Port:** 8094  
**Purpose:** Evaluates CQL expressions for clinical decision support.

#### Key Features:
- **CQL Evaluation:**
  - Patient evaluation by CQL library
  - Expression evaluation
  - Predefined CQL library evaluation
  - Encounter-based evaluation
  
- **Clinical Decision Support:**
  - Evidence-based care guidelines
  - Quality measure evaluation
  - Clinical rule execution

#### Configuration:
- CQL library path configuration
- Valueset path configuration
- FHIR server integration

#### Integrations:
- SPICE Service (patient data)
- FHIR Server (FHIR resources for CQL evaluation)

---

### 12. Spice Connect Service
**Type:** Microservice  
**Port:** 8095  
**Purpose:** Integration service for external systems and reporting, particularly for MOH (Ministry of Health) report generation.

#### Key Features:
- **MOH Report Generation:**
  - MOH-740 report generation
  - Integration with CFR Service for reporting analytics
  - Report data transformation and formatting
  - Excel file generation for MOH reports
  
- **External System Integration:**
  - KHIS (Kenya Health Information System) integration
  - Data transformation for external systems
  - Report export functionality

#### Database Tables:
- Uses Core Database for data access
- Reads from shared clinical and patient tables

#### Integrations:
- CFR Service (reporting analytics via Feign client)
- Core Database (patient and clinical data)
- AWS S3 (report file storage)
- Redis (caching)
- Common Service (shared components)

---

## Technology Stack Summary

### Backend
- **Language:** Java 21
- **Framework:** Spring Boot 3.2.x
- **Microservices:** Spring Cloud OpenFeign
- **Security:** Spring Security, JWT
- **ORM:** Spring Data JPA, Hibernate
- **Database Migration:** Flyway

### Databases
- **Primary DB:** PostgreSQL (multiple instances)
- **Cache:** Redis (Jedis)
- **Search:** Elasticsearch (optional, for FHIR Server)

### Messaging
- **Message Queues:** RabbitMQ, AWS SQS
- **Distributed Locking:** ShedLock

### Cloud Services
- **Storage:** AWS S3
- **Messaging:** AWS SQS
- **SMS:** AWS SNS, Twilio, Digimiles

### Healthcare Standards
- **FHIR:** HAPI FHIR R4
- **CQL:** Clinical Quality Language

### API Documentation
- **Swagger/OpenAPI:** SpringDoc OpenAPI 3.0

### Build & Deployment
- **Build Tool:** Maven
- **Containerization:** Docker
- **Orchestration:** Kubernetes (EKS)
- **API Gateway:** Nginx

---

## Deployment Architecture

### Development/Production Setup
- **API Gateway:** Nginx (port 80) routes requests to appropriate services
- **Service Discovery:** Direct service-to-service communication via Feign clients
- **Database:** Separate PostgreSQL instances for core, FHIR, and reporting
- **Caching:** Shared Redis instance
- **File Storage:** AWS S3 buckets with folder-based organization

### Port Allocation
| Service | Port | Path Prefix |
|---------|------|-------------|
| Auth Service | 8089 | `/auth-service/` |
| User Service | 8085 | `/user-service/` |
| Admin Service | 8086 | `/admin-service/` |
| SPICE Service | 8087 | `/spice-service/` |
| FHIR Mapper | 8092 | `/fhir-mapper/` |
| FHIR Server | 8091 | `/fhir-server/` |
| Notification Service | 8084 | `/notification-service/` |
| Offline Service | 8093 | `/offline-service/` |
| CFR Service | 8050 | `/cfr-service/` |
| CQL Service | 8094 | `/cql-service/` |
| Spice Connect | 8095 | `/spice-connect/` |

---

## Data Flow Examples

### Patient Registration Flow
1. Client → Nginx → User Service (authenticate)
2. Client → Nginx → SPICE Service (create patient)
3. SPICE Service → FHIR Mapper (map to FHIR)
4. FHIR Mapper → FHIR Server (store Patient resource)
5. SPICE Service → Notification Service (send welcome notification)
6. Response returned to client

### Offline Sync Flow
1. Mobile App (offline) → Stores data locally
2. When online → Mobile App → Offline Service (sync request)
3. Offline Service → SPICE Service (validate and store)
4. Offline Service → FHIR Mapper (sync to FHIR)
5. Offline Service → Notification Service (sync confirmation)
6. Response to mobile app

### Prescription Flow
1. Clinician → SPICE Service (create prescription)
2. SPICE Service → FHIR Mapper (map MedicationRequest)
3. FHIR Mapper → FHIR Server (store FHIR resource)
4. SPICE Service → AWS S3 (store signature)
5. SPICE Service → Notification Service (notify patient via Email/SMS - Twilio, AWS SNS, or Digimiles)
6. Response to clinician

---

## Key Features in UHIS-Dev Branch

### New Services
- **Spice Connect Service (Port 8095):** Integration service for external systems and MOH report generation. Handles MOH-740 report generation and integration with CFR Service for reporting analytics.

### New Features

#### 1. Sub-Village Management
- **Geographic Hierarchy Extension:** Added sub-village level to geographic hierarchy (Country → District → Chiefdom → Village → **Sub Village**)
- **Automatic Code Generation:** Sub-village codes are automatically generated (V001, V002, V003, etc.) when not provided
- **Excel Upload/Download:** Support for sub-village data in region details Excel upload/download
- **API Support:** Complete CRUD APIs for sub-village management
- **Related Documentation:** See `user-service/docs/design/SUB_VILLAGE_IMPLEMENTATION_SUMMARY.md`

#### 2. Shasthya Shebika (SS) Assignment
- **Community Health Worker Management:** SS entities assigned to Shastiya Kormi (SK) users
- **Sub-Village Assignment:** SS can be assigned multiple sub-villages (one-to-many)
- **Constraint Enforcement:** Each sub-village can only be assigned to one active SS (one-to-one constraint enforced at database level)
- **SS ID Management:** SS IDs (SS01-SS50) managed through metadata system
- **Role-Based Access:** SHASTIYA_KORMI role for SK users with appropriate API permissions
- **Static Data Integration:** SS and sub-village data available in mobile app static data API
- **Related Documentation:** See `user-service/docs/design/SHASTHYA_SHEBIKA_SS_ASSIGNMENT_SUMMARY.md`

#### 3. Enhanced Static Data API
- **Sub-Village Support:** Static data API includes sub-villages in array format (can be filtered/grouped by villageId)
- **SS Data Integration:** SS data included for SHASTIYA_KORMI role users
- **Role-Based Filtering:** SS data only returned for appropriate user roles

### Database Changes
- **New Tables:**
  - `sub_village` - Sub-village entities with village reference
  - `shasthya_shebika` - SS entities assigned to SK users
  - `ss_sub_village` - Junction table for SS-sub-village assignments
  - `meta_data` - Extended metadata including SS prefix values
- **Schema Updates:**
  - `user` table: Added `email` column
  - `rx_buddy_follow_up` table: Added `next_visit_date` column
  - `health_facility_type` table: Added `country_id` column

### Configuration Differences
- **FHIR Server Port:** Configurable via environment variable `FHIR_SERVER_PORT` instead of hardcoded
- **UHIS-Specific Configurations:** Various follow-up and workflow configurations tailored for UHIS deployment
- **Multi-Provider SMS Support:** Notification Service supports Twilio, AWS SNS, and Digimiles SMS providers

---

## Security Architecture

- **Authentication:** JWT-based token authentication
- **Authorization:** Role-based access control (RBAC)
- **API Security:** Spring Security filters
- **Data Security:** Encrypted passwords, secure file storage
- **Network Security:** HTTPS (in production), CORS configuration
- **Token Management:** Redis-based token storage and validation

---

## Scalability & Performance

- **Horizontal Scaling:** Kubernetes-based deployment allows service scaling
- **Caching:** Redis for frequently accessed data
- **Database Optimization:** Indexed tables, connection pooling
- **Async Processing:** Message queues for background jobs
- **Load Balancing:** Nginx load balancing (in production)

---

## Monitoring & Observability

- **Logging:** Logback with file-based logging
- **Health Checks:** Spring Boot Actuator endpoints
- **API Documentation:** Swagger UI for all services
- **Error Tracking:** Centralized exception handling

---

*Document Version: 2.0*  
*Last Updated: February 2026*  
*Branch: uhis-dev*

