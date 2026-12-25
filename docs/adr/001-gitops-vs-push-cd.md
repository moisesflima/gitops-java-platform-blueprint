# ADR 001: GitOps vs Push-CD

## Status
Accepted

## Context
We need to decide on the deployment strategy for the GitOps Java Platform Blueprint:
1. **GitOps**: Argo CD (or Flux) continuously synchronizes the cluster state from Git
2. **Push-CD**: CI/CD pipeline (GitHub Actions, Jenkins) pushes deployments to Kubernetes

## Decision
We choose **GitOps** as the primary deployment methodology, with Push-CD as a secondary capability.

## Rationale

### GitOps Advantages
- **Declarative Desired State**: All cluster state defined in Git; the reconciliator (Argo CD) ensures actual state matches desired state
- **Audit Trail**: Every change is a commit with full history; impossible to accidentally drift
- **Rollback Simplicity**: Revert to previous commit; Argo CD automatically syncs back
- **No Credentials in CI**: Argo CD uses the cluster's service account; no cloud credentials in GitHub Actions
- **Progressive Delivery**: Built-in canary and blue-green via Argo Rollouts integration
- **Human-Readable**: YAML manifests are reviewable; diff-driven changes

### Push-CD Advantages
- **Faster Initial Setup**: No need to install Argo CD/Flux
- **Fine-Grained Control**: Custom scripts for exact deployment sequences
- **Multi-Cluster**: Can deploy to heterogeneous clusters without a central reconciliator

### GitOps Disadvantages
- **Learning Curve**: Team needs to understand Argo CD concepts (apps, apps sets, sync windows)
- **Reconciliation Delay**: Changes take time to propagate (typically seconds, but configurable)
- **Auto-Sync Risk**: Accidental auto-sync from unknown branches if not configured properly

### Push-CD Disadvantages
- **Credential Exposure**: CI pipelines often need cloud/provider credentials in secrets
- **State Drift**: Easy for cluster to drift from Git if someone `kubectl apply` manually
- **Ephemeral History**: Pipeline runs are transient; harder to audit exact cluster state at a point in time
- **Manual Verification**: Must manually verify CI green ≡ cluster desired state

## Consequences

### Positive
- **Single Source of Truth**: Git is the only source of cluster configuration
- **Automatic Rollback**: `git revert` + push = cluster reverts
- **Change Visibility**: PR reviews catch bad manifests before they reach the cluster
- **Supply Chain Security**: No cloud credentials in CI; workload identities only

### Negative
- **Operational Overhead**: Argo CD must be installed, configured, and maintained
- **Sync Windows**: Changes may be delayed by the sync interval (configurable to <30s)
- **Initial Complexity**: First-time setup requires cluster permissions, RBAC, etc.

### Mitigations
- Configure `autosync: false` and require manual sync for production (prevents accidental changes)
- Use `destinationServer` to point Argo CD at the correct API server
- Document the "GitOps Workflow" in the team handbook
- Use `resourceFilters` to limit what Argo CD watches
- Set up alerting on `OutOfSync` conditions

## GitOps Workflow

```bash
# 1. Developer creates feature branch
git checkout -b feature/new-endpoint

# 2. Modify manifests in deploy/
# 3. Submit PR
# 4. Review manifests (kubectl diff, kustomize tree)
# 5. Merge to main

# 6. Point Argo CD at main branch
# 7. Manual sync (or auto-sync if enabled for dev)
kubectl argo cd app sync catalog-api

# 8. Verify rollout
kubectl get pods -n dev -l app=catalog-api
kubectl rollout status deployment/catalog-api -n dev
```

## Alternatives Considered

### Pure Push-CD (GitHub Actions + kubectl)
- **Rejected**: Credentials in CI, state drift risk, no inherent audit trail, harder rollback

### Argo CD with Auto-Sync
- **Considered**: Simpler developer experience
- **Mitigated**: Enabled only for dev/staging; production requires manual sync

### Flux v2
- **Considered**: Lightweight GitOps, no central controller
- **Rejected**: Missing some Argo CD features (app sets, rollouts UI, nested apps); Argo CD chosen for maturity and UI

## References
- [Argo CD Documentation](https://argo-cd.readthedocs.io/en/stable/getting_started/)
- [GitOps Working Group - CNCF](https://www.cncf.io/projects/gitops/)
- [Weave GitOps](https://www.weave.works/technologies/gitops/)