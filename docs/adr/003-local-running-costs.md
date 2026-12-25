# ADR 003: Local Running Costs

## Status
Accepted

## Context
The GitOps Java Platform Blueprint needs to be demonstrably runnable on a developer's laptop. We need to document and minimize the resource requirements for local development.

## Decision
We document explicit resource thresholds and provide scripts to adapt to lower-resource environments.

## Rationale

### Development Environment Requirements
| Resource | Minimum | Recommended | Notes |
|----------|---------|-------------|-------|
| CPU | 2 cores | 4 cores | Kind control plane + Argo CD + workloads |
| RAM | 4 GB | 8 GB | Docker desktop, Temporal, PostgreSQL, Argo CD |
| Disk | 20 GB free | 40 GB free | Kind cluster images, Docker layers |
| OS | macOS, Linux, WSL2 Windows | Any supported | Kind runs everywhere Docker does |
| Cloud Not Required | Yes | Yes | All components run locally |

### Cost-Saving Configurations
| Feature | Default | Cost-Saving Alternative | Impact |
|---------|---------|------------------------|--------|
| Argo CD | Enabled | Disabled (`bootstrap.sh` opt-in) | Saves ~2GB RAM, ~1 CPU |
| Prometheus Operator | Enabled | Disabled | Saves ~500MB RAM |
| Replica Count (dev overlay) | 2 | 1 | Cuts pod resource usage by half |
| Kind Node Image | `kindest/node:v1.29.0` | `kindest/node:v1.25.0` | Slightly smaller footprint |

### Provided Scripts
- `scripts/bootstrap.sh` - Install kind, Argo CD, optional components with flags
- `scripts/cleanup.sh` - Remove all resources cleanly
- `scripts/build-load.sh` - Build Docker image and load into kind

### Recommended Local Setup
```bash
# Minimal setup: kind cluster only, no Argo CD
./scripts/bootstrap.sh --no-argo-cd --no-monitoring

# Full setup: kind + Argo CD + monitoring
./scripts/bootstrap.sh
```

### Resource Monitoring
```bash
# Check cluster resources
kubectl top nodes
kubectl top pods --all-namespaces

# Kind-specific: view resource usage
docker stats $(docker ps -q --filter "name=kind")
```

## Consequences

### Positive
- **Laptop-Friendly**: Developers can run the full platform on typical developer machines
- **No Cloud Costs**: Everything runs locally; zero infrastructure cost for demos
- **Clear Thresholds**: Documented minimums prevent "it works on my machine" surprises
- **Adaptable**: Scripts allow toggling expensive components

### Negative
- **Kind Limitations**: Kind is single-control-plane; not representative of multi-node production
- **Docker Desktop**: On macOS, Docker Desktop is commercial for large enterprises
- **Resource Contention**: Multiple POCs running simultaneously may exceed laptop resources

### Mitigations
- Use `kind` instead of `minikube` or `EKS` for lower resource usage
- Provide `--no-argo-cd` flag to bootstrap script for minimal setup
- Document `docker stats` for monitoring resource usage
- Encourage running one POC at a time

## References
- [Kind Resource Requirements](https://kind.sigs.k8s.io/docs/user/quick-start/#before-you-begin)
- [Docker Desktop System Requirements](https://www.docker.com/products/docker-desktop/)
- [Argo CD Resource Guide](https://argo-cd.readthedocs.io/en/stable/getting_started/#resources)