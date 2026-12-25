# ADR 002: Helm vs Kustomize

## Status
Accepted

## Context
We need to choose the tool for packaging Kubernetes manifests in the GitOps Java Platform Blueprint:
1. **Helm**: The de facto standard chart template engine
2. **Kustomize**: Native Kubernetes tool, no template engine

## Decision
We choose **Kustomize** as the primary overlay customization tool, with **Helm** available for scenarios requiring chart features.

## Rationale

### Kustomize Advantages
- **Native Kubernetes**: No template engine; outputs valid Kubernetes YAML
- **No Template Logic**: Avoids `{{ }}` escaping issues, complex conditionals
- **Built-in Capabilities**: Resources of, images, namePrefix, namespace, patches, etc.
- **Declarative Overlays**: `base` + `overlay` pattern; explicit dependency management
- **No Ownership**: No Helm repository maintenance, chart versioning, or repository dependencies
- **Static Analysis**: YAML is directly inspectable; no hidden rendering steps
- **GitOps Friendly**: Pure YAML diffs; Argo CD sees exact changes

### Helm Advantages
- **Chart Repository**: Helm Hub, Artifact Hub for sharing charts
- **Template Power**: Complex conditional logic, loops, functions
- **Values Hierarchy**: `values.yaml` → `--set` → environment overrides
- **Wide Adoption**: Most teams already know Helm; easier onboarding
- **Application Lifecycle**: `helm upgrade`, `helm rollback`, `helm history`
- **Package Manager**: `helm install`, `helm uninstall`, `helm repo` management

### Kustomize Disadvantages
- **Limited Expressiveness**: No `if/else`, `for` loops, or complex functions
- **Learning Curve**: New syntax (`commonLabels`, `patchesStrategicMerge`, etc.)
- **Chart Ecosystem**: Most open-source charts are Helm-based; converting is effort

### Helm Disadvantages
- **Template Complexity**: `{{- if ... }}` can become unwieldy
- **Secret Management**: Often requires external tools (Sealed Secrets, Bitnami External Secrets)
- **Chart Maintenance**: Version pinning, repository updates, dependency conflicts
- **Rendering Non-Determinism**: Two `helm template` runs may produce slightly different YAML

## Consequences

### Positive (Kustomize)
- **Readable Diffs**: `kubectl apply -k` produces clean diffs; Argo CD sees exact changes
- **No Render Surprises**: YAML output is predictable; no hidden template logic
- **Simpler CI**: `kustomize build` is fast, deterministic, no external dependencies
- **Native Tooling**: `kubectl kustomize`, `kubectl apply -k` are built-in

### Negative (Kustomize)
- **Complexity Migration**: If later needing Helm charts, conversion effort required
- **Learning Curve**: Strategic merge patches and patch formats require familiarity

### Mitigations
- Start with simple `kustomization.yaml`; add patches strategically as needs grow
- Document the `base`/`overlay` structure for new team members
- Keep Helm as an option for third-party charts; use Kustomize for in-house manifests
- Use `kustomize edit add annotation` and `kustomize edit add label` for simple customizations

## When to Use Helm vs Kustomize

| Use Kustomize When... | Use Helm When... |
|----------------------|------------------|
| Building in-house manifests | Consuming third-party charts |
| Base/overlay pattern needed | Need chart versioning/repositories |
| Clean git diffs required | Need `helm search/repo/list` |
| Avoid template logic | Need complex conditionals/loops |
| GitOps with Argo CD | Need application lifecycle management |

## Implementation Pattern

```yaml
# deploy/base/kustomization.yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization

resources:
  - deployment.yaml
  - service.yaml
  - configmap.yaml

commonLabels:
  app: catalog-api
  managed-by: kustomize

images:
  - name: ghcr.io/your-org/catalog-api
    newTag: latest

patchesStrategicMerge:
  - deployment.yaml
  - service.yaml

# deploy/overlays/dev/kustomization.yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization

bases:
  - ../../base

namePrefix: dev-

patches:
  - patch: |-
      apiVersion: apps/v1
      kind: Deployment
      metadata:
        name: catalog-api
      spec:
        replicas: 1
```

## References
- [Kustomize Documentation](https://kustomize.io/docs/)
- [Helm Documentation](https://helm.sh/docs/)
- [CNCF Gitops Working Group Recommendations](https://www.cncf.io/projects/gitops/)
- [Argo CD Kustomize Support](https://argo-cd.readthedocs.io/en/stable/operator-guide/sync/#kustomize)