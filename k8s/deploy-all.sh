#!/bin/bash

echo "Deploying Mentor Management System to Kubernetes..."

# Create namespace
kubectl apply -f namespace.yaml

# Deploy Eureka Server first (service discovery)
kubectl apply -f eureka-server.yaml
echo "Waiting for Eureka Server to be ready..."
sleep 30

# Deploy API Gateway
kubectl apply -f api-gateway.yaml
echo "Waiting for API Gateway to be ready..."
sleep 20

# Deploy all microservices
kubectl apply -f user-service.yaml
kubectl apply -f student-service.yaml
kubectl apply -f mentor-service.yaml
kubectl apply -f session-service.yaml
kubectl apply -f feedback-service.yaml
kubectl apply -f rating-service.yaml
kubectl apply -f session-notes-service.yaml
kubectl apply -f admin-service.yaml

echo "Deployment complete!"
echo ""
echo "Check status with: kubectl get pods -n mentor-management"
echo "Access Eureka: http://44.221.48.57:30761"
echo "Access API Gateway: http://44.221.48.57:30080"
