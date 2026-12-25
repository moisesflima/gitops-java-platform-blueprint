#!/bin/bash
# Cleanup script for GitOps Java Platform Blueprint
# Safely removes all created resources

set -e

echo "=========================================="
echo "Cleanup GitOps Java Platform Blueprint"
echo "=========================================="

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# Confirm before cleanup
print_warning "This will stop and remove:"
print_warning "  - Kind cluster 'portfolio-gitops'"
print_warning "  - All Kubernetes resources (Argo CD, deployments, services)"
print_warning "  - All Docker containers and networks"
print_warning "  - Persistent volumes"
read -p "Are you sure you want to continue? (y/N) " -n 1 -r
echo

if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Cleanup cancelled."
    exit 0
fi

# Delete kind cluster
print_warning "Deleting kind cluster..."
kind delete cluster --name portfolio-gitops 2>/dev/null || true

# Remove Docker images (optional)
read -p "Remove Docker images? (y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    print_warning "Removing catalog-api image..."
    docker rmi ghcr.io/your-org/catalog-api:latest 2>/dev/null || true
    docker rmi catalog-api:latest 2>/dev/null || true
fi

print_success "Cleanup complete!"
echo "Note: Maven build artifacts in target/ directories were not removed."
echo "Run 'mvn clean' in each module if you want to remove those as well."