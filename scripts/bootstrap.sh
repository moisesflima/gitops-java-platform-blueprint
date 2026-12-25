#!/bin/bash
# Bootstrap script for GitOps Java Platform Blueprint
# Creates kind cluster and installs required components

set -e

echo "=========================================="
echo "GitOps Java Platform Bootstrap"
echo "=========================================="

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_phase() {
    echo -e "\n${BLUE}=== $1 ===${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# Check prerequisites
print_phase "Checking Prerequisites"

command -v kind >/dev/null 2>&1 || { print_error "kind not installed. Install from https://kind.sigs.k8s.io/"; exit 1; }
command -v kubectl >/dev/null 2>&1 || { print_error "kubectl not installed."; exit 1; }
command -v kustomize >/dev/null 2>&1 || { print_warning "kustomize not installed. Using kubectl kustomize instead."; }
command -v docker >/dev/null 2>&1 || { print_error "docker not installed."; exit 1; }

print_success "All prerequisites available"

# Create kind cluster
print_phase "Creating Kind Cluster"

CLUSTER_NAME="portfolio-gitops"

if kind get clusters | grep -q "^${CLUSTER_NAME}$"; then
    print_warning "Cluster ${CLUSTER_NAME} already exists"
else
    cat <<EOF | kind create cluster --name ${CLUSTER_NAME} --config=-
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
name: ${CLUSTER_NAME}
nodes:
  - role: control-plane
    kubeadmConfigPatches:
      - |
        kind: InitConfiguration
        nodeRegistration:
          kubeletExtraArgs:
            node-labels: "ingress-ready=true"
    extraPortMappings:
      - containerPort: 80
        hostPort: 80
        protocol: TCP
      - containerPort: 443
        hostPort: 443
        protocol: TCP
EOF
    print_success "Cluster ${CLUSTER_NAME} created"
fi

# Wait for cluster to be ready
print_phase "Waiting for Cluster Ready"
kubectl wait --for=condition=Ready nodes --all --timeout=120s
print_success "Cluster ready"

# Install NGINX Ingress Controller
print_phase "Installing NGINX Ingress Controller"
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml
kubectl wait --namespace ingress-nginx \
  --for=condition=ready pod \
  --selector=app.kubernetes.io/component=controller \
  --timeout=120s
print_success "Ingress controller installed"

# Create namespaces
print_phase "Creating Namespaces"
kubectl create namespace dev --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace staging --dry-run=client -o yaml | kubectl apply -f -
print_success "Namespaces created"

# Install Argo CD (optional, for full GitOps demo)
print_phase "Installing Argo CD (Optional)"
read -p "Install Argo CD? (y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    kubectl create namespace argocd --dry-run=client -o yaml | kubectl apply -f -
    kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
    kubectl wait --namespace argocd \
      --for=condition=ready pod \
      --selector=app.kubernetes.io/name=argocd-server \
      --timeout=180s
    print_success "Argo CD installed"
    
    # Port forward for access
    print_warning "Access Argo CD at https://localhost:8080 (port-forward in background)"
    kubectl port-forward svc/argocd-server -n argocd 8080:443 > /dev/null 2>&1 &
    echo "  Username: admin"
    echo "  Password: $(kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d)"
else
    print_warning "Skipping Argo CD installation"
fi

# Install Prometheus Operator (for monitoring)
print_phase "Installing Prometheus Operator (Optional)"
read -p "Install Prometheus Operator for monitoring? (y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    kubectl create namespace monitoring --dry-run=client -o yaml | kubectl apply -f -
    kubectl apply -f https://raw.githubusercontent.com/prometheus-operator/prometheus-operator/main/bundle.yaml
    kubectl wait --namespace monitoring \
      --for=condition=ready pod \
      --selector=app.kubernetes.io/name=prometheus-operator \
      --timeout=120s
    print_success "Prometheus Operator installed"
else
    print_warning "Skipping Prometheus Operator"
fi

print_phase "Bootstrap Complete"
echo "Cluster: ${CLUSTER_NAME}"
echo "Namespaces: dev, staging"
echo ""
echo "Next steps:"
echo "  1. Build and load image: ./scripts/build-load.sh"
echo "  2. Deploy to dev: kubectl apply -k deploy/overlays/dev"
echo "  3. Deploy to staging: kubectl apply -k deploy/overlays/staging"
echo "  4. Run demo: ./scripts/demo.sh"