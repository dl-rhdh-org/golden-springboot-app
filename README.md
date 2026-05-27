# golden-springboot-app

Spring Boot service on cluster1 via GitOps (Quay + Argo CD)

## Layout

```text
.
├── Dockerfile
├── catalog-info.yaml
├── pom.xml
├── src/main/java/com/demo/goldenspringbootapp/
└── .github/workflows/
    ├── ci.yml
    ├── container-build-quay.yml
    └── promote-gitops.yml
```

Runtime manifests live in **`dl-rhdh-org/infrastructure-gitops-repo`** under
`deployments/apps/golden-springboot-app/workload.yaml`, synced by Argo CD ApplicationSet
**dev-apps-placement** (ACM Placement **dev-placement**).

## Local

```bash
mvn verify
mvn spring-boot:run
curl -s http://127.0.0.1:8080/healthz
```

## GitHub Actions secrets

| Secret | Purpose |
|--------|---------|
| `QUAY_USERNAME` | Quay robot or user for push |
| `QUAY_PASSWORD` | Quay password or token |
| `GITOPS_PAT` | PAT with write access to `dl-rhdh-org/infrastructure-gitops-repo` |

Optional: `SONAR_TOKEN` if Sonar scan is enabled in CI.

## CI flow

1. **ci.yml** — `mvn verify` on push/PR.
2. **container-build-quay.yml** — build and push to `cc-registry-quay-openshift-operators.apps.cluster-6d65r.dynamic2.redhatworkshops.io/demo-apps/golden-springboot-app`.
3. **promote-gitops.yml** — after a successful image build on `main`, updates the Deployment image in the GitOps repo; Argo CD deploys to **cluster1**.

Merge the RHDH-generated GitOps PR **before** the first `main` push (or rely on **promote-gitops** —
it polls GitHub for the manifest on `main` for up to ~15 minutes after the image build).

Health checks use **`/healthz`** on port **8080** to match the shared GitOps workload manifest.
