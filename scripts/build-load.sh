#!/bin/bash
# Build and load Docker images into kind cluster

set -e

echo "=========================================="
echo "Build and Load Images"
echo "=========================================="

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# Build and load catalog-api
print_success "Building catalog-api image..."
cd C:\Development\projects\gitops-java-platform-blueprint
cd catalog-api

# Build using Maven Spring Boot plugin
./mvnw spring-boot:build-image -Dspring-boot.build-image.skip=false 2>&1 | tail -20

# Load into kind
print_success "Loading catalog-api into kind..."
kind load docker-image ghcr.io/your-org/catalog-api:latest --name portfolio-gitops 2>/dev/null || \
  kind load docker-image catalog-api:latest --name portfolio-gitops

print_success "catalog-api image loaded"

# Load other images if needed
# kind load docker-image onboarding-api:latest --name portfolio-gitops 2>/dev/null || true
# kind load docker-image onboarding-worker:latest --name portfolio-gitops 2>/dev/null || true

echo ""
echo "Images loaded successfully"
echo "To verify: kind get images --name portfolio-gitops"