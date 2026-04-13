# DEPLOYMENT.md - Deployment Guide

## Table of Contents
- [Docker Deployment](#docker-deployment)
- [Kubernetes Deployment](#kubernetes-deployment)
- [Cloud Platforms](#cloud-platforms)
- [Production Checklist](#production-checklist)

## Docker Deployment

### Build Docker Image

```bash
# Build the Docker image
docker build -t cert-management:1.0.0 .

# Tag for container registry
docker tag cert-management:1.0.0 your-registry/cert-management:1.0.0
```

### Run with Docker Compose

```bash
# Start all services (PostgreSQL + Application)
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down

# Stop and remove volumes (WARNING: deletes database)
docker-compose down -v
```

### Run Individual Docker Container

```bash
# Create network
docker network create cert_network

# Run PostgreSQL
docker run -d \
  --name cert_db \
  --network cert_network \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=cert_management_db \
  -v postgres_data:/var/lib/postgresql/data \
  postgres:15-alpine

# Run Application
docker run -d \
  --name cert_app \
  --network cert_network \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://cert_db:5432/cert_management_db \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e APP_JWT_SECRET=your-secure-jwt-secret \
  cert-management:1.0.0
```

## Kubernetes Deployment

### Prerequisites
- kubectl installed and configured
- Kubernetes cluster running (Docker Desktop, Minikube, or cloud)
- Docker image pushed to container registry

### Create Kubernetes Manifests

#### 1. Namespace
```yaml
# namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: cert-management
```

#### 2. ConfigMap
```yaml
# configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: cert-app-config
  namespace: cert-management
data:
  application.yml: |
    spring:
      datasource:
        url: jdbc:postgresql://postgres:5432/cert_management_db
      jpa:
        hibernate:
          ddl-auto: update
```

#### 3. Secret
```yaml
# secret.yaml
apiVersion: v1
kind: Secret
metadata:
  name: cert-app-secret
  namespace: cert-management
type: Opaque
data:
  db-password: cG9zdGdyZXM=  # base64 encoded 'postgres'
  jwt-secret: eW91ci1zZWN1cmUtand0LXNlY3JldA==  # base64 encoded secret
```

#### 4. PostgreSQL Service
```yaml
# postgres-service.yaml
apiVersion: v1
kind: Service
metadata:
  name: postgres
  namespace: cert-management
spec:
  ports:
  - port: 5432
    targetPort: 5432
  selector:
    app: postgres
```

#### 5. PostgreSQL Deployment
```yaml
# postgres-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: postgres
  namespace: cert-management
spec:
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
      - name: postgres
        image: postgres:15-alpine
        ports:
        - containerPort: 5432
        env:
        - name: POSTGRES_DB
          value: cert_management_db
        - name: POSTGRES_USER
          value: postgres
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: cert-app-secret
              key: db-password
        volumeMounts:
        - name: postgres-data
          mountPath: /var/lib/postgresql/data
        livenessProbe:
          exec:
            command:
            - /bin/sh
            - -c
            - pg_isready -U postgres
          initialDelaySeconds: 30
          periodSeconds: 10
      volumes:
      - name: postgres-data
        emptyDir: {}
```

#### 6. App Service
```yaml
# app-service.yaml
apiVersion: v1
kind: Service
metadata:
  name: cert-app-service
  namespace: cert-management
spec:
  type: LoadBalancer
  ports:
  - port: 8080
    targetPort: 8080
    protocol: TCP
  selector:
    app: cert-app
```

#### 7. App Deployment
```yaml
# app-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: cert-app
  namespace: cert-management
spec:
  replicas: 2
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
  selector:
    matchLabels:
      app: cert-app
  template:
    metadata:
      labels:
        app: cert-app
    spec:
      containers:
      - name: cert-app
        image: your-registry/cert-management:1.0.0
        imagePullPolicy: IfNotPresent
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:postgresql://postgres:5432/cert_management_db
        - name: SPRING_DATASOURCE_USERNAME
          value: postgres
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: cert-app-secret
              key: db-password
        - name: APP_JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: cert-app-secret
              key: jwt-secret
        livenessProbe:
          httpGet:
            path: /v3/api-docs
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /v3/api-docs
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5
        resources:
          requests:
            cpu: 500m
            memory: 512Mi
          limits:
            cpu: 1000m
            memory: 1Gi
```

### Deploy to Kubernetes

```bash
# Create namespace
kubectl apply -f namespace.yaml

# Create ConfigMap and Secrets
kubectl apply -f configmap.yaml
kubectl apply -f secret.yaml

# Deploy PostgreSQL
kubectl apply -f postgres-service.yaml
kubectl apply -f postgres-deployment.yaml

# Wait for PostgreSQL to be ready
kubectl wait --for=condition=ready pod -l app=postgres -n cert-management --timeout=300s

# Deploy Application
kubectl apply -f app-service.yaml
kubectl apply -f app-deployment.yaml

# Verify deployment
kubectl get pods -n cert-management
kubectl get svc -n cert-management

# Get external IP
kubectl get svc cert-app-service -n cert-management
```

## Cloud Platforms

### Azure App Service

```bash
# Login to Azure
az login

# Create resource group
az group create --name cert-management --location eastus

# Create App Service Plan
az appservice plan create \
  --name cert-plan \
  --resource-group cert-management \
  --sku B2

# Create Web App
az webapp create \
  --resource-group cert-management \
  --plan cert-plan \
  --name cert-app-service \
  --runtime "JAVA|17-java17"

# Deploy JAR
az webapp up \
  --resource-group cert-management \
  --name cert-app-service \
  --runtime "JAVA|17-java17" \
  --artifact-path target/cert-lifecycle-management-1.0.0.jar
```

### AWS ECS

```bash
# Create ECR repository
aws ecr create-repository --repository-name cert-management

# Build and push image
docker build -t cert-management:1.0.0 .
docker tag cert-management:1.0.0 <account-id>.dkr.ecr.<region>.amazonaws.com/cert-management:1.0.0
docker push <account-id>.dkr.ecr.<region>.amazonaws.com/cert-management:1.0.0

# Create ECS cluster
aws ecs create-cluster --cluster-name cert-management

# Create task definition (task-definition.json)
# Deploy to ECS
aws ecs create-service \
  --cluster cert-management \
  --service-name cert-app \
  --task-definition cert-management:1 \
  --desired-count 2
```

## Production Checklist

- [ ] Change JWT secret to a strong random value
- [ ] Update database credentials
- [ ] Configure HTTPS/SSL
- [ ] Set up database backups
- [ ] Configure logging aggregation
- [ ] Set up monitoring and alerts
- [ ] Configure auto-scaling
- [ ] Set up CDN for static content
- [ ] Implement rate limiting
- [ ] Set up security scanning
- [ ] Configure CORS properly
- [ ] Set up API gateway
- [ ] Implement request/response logging
- [ ] Configure database connection pooling
- [ ] Set up health checks
- [ ] Configure graceful shutdown
- [ ] Set up load balancer
- [ ] Configure WAF rules
- [ ] Set up secret management
- [ ] Configure audit logging

## Monitoring

```bash
# View pod logs
kubectl logs -f deployment/cert-app -n cert-management

# Describe deployment
kubectl describe deployment cert-app -n cert-management

# Get deployment events
kubectl get events -n cert-management

# Scale deployment
kubectl scale deployment cert-app --replicas=3 -n cert-management
```

