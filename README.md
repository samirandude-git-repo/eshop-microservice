# eshop-microservices (Spring Boot)

Spring Boot / Java 17 skeleton that mirrors the layout of `aspnetrun/run-aspnetcore-microservices`.
Only the architecture is provided; business logic is intentionally left empty.

```
src/
  pom.xml                          parent POM (EShop.sln equivalent)
  docker-compose.yml               service + image definitions
  docker-compose.override.yml      ports, env vars, dependencies
  api-gateways/yarp-api-gateway    Spring Cloud Gateway
  building-blocks/                 shared libs (CQRS, exceptions, pagination, messaging)
  services/catalog/catalog-api     vertical slice, PostgreSQL
  services/basket/basket-api       vertical slice, PostgreSQL + Redis + gRPC client + RabbitMQ publisher
  services/discount/discount-grpc  gRPC server, SQLite
  services/ordering/               clean architecture: domain / application / infrastructure / api (SQL Server, RabbitMQ consumer)
  web-apps/shopping-web            Thymeleaf UI + OpenFeign
```

## Build

```bash
cd src
mvn clean package -DskipTests
```

## Run everything with Docker

```bash
cd src
docker compose up --build
```

(`docker-compose.override.yml` is merged automatically.)

| Service | HTTP | Actuator |
|---|---|---|
| catalog-api | 6000 | 6060 |
| basket-api | 6001 | 6061 |
| discount-grpc | 6002 (gRPC 9090) | 6062 |
| ordering-api | 6003 | 6063 |
| yarp-api-gateway | 6004 | 6064 |
| shopping-web | 6005 | 6065 |

Gateway routes: `/catalog-service/**`, `/basket-service/**`, `/ordering-service/**`.

## Notes

- Dockerfiles use the `src` folder as build context and the same stages as the original: `base` -> `build` -> `publish` -> `final`, running as a non-root user and exposing 8080 (app) and 8081 (actuator).
- SQL Server does not create the database automatically. Create `OrderDb` once before starting ordering-api.
- Flyway migration folders (`db/migration`) are empty; add `V1__init.sql` per service.
- Add a Maven wrapper with `mvn wrapper:wrapper` if you want one.

## Product API local run and load test

The Product API uses PostgreSQL so all replicas read and write the same product data. `GET /api/products` returns a page of up to 100 products by default; pass `page` and `size` to read other pages (`size` is capped at 200). Start the local database and API with Docker Desktop running:

```powershell
docker compose -f src/docker-compose.yml up -d --build
Invoke-RestMethod http://localhost:18080/actuator/health/readiness
Invoke-RestMethod http://localhost:18080/api/products
```

Open Swagger UI at `http://localhost:18080/swagger-ui/index.html` or the OpenAPI JSON at `http://localhost:18080/v3/api-docs`. Use **Try it out** in Swagger UI to call the product endpoints.

Run the six-minute k6 read workload (25, then 100, then 250 virtual users). Docker runs k6, so a local k6 installation is not needed:

```powershell
$scriptPath = Join-Path (Get-Location) 'load-test'
docker run --rm --network src_default `
  -e BASE_URL=http://product-api:80 `
  -v "${scriptPath}:/scripts:ro" `
  grafana/k6 run /scripts/product-api.js
```

To make the response closer to a catalog with data, seed 10,000 rows before the run:

```powershell
Get-Content load-test/seed-products.sql | docker exec -i src-postgres-1 psql -U eshop -d products
```

This local Compose setup starts one API container for a baseline run. The following commands deploy the app to Minikube and create a local PostgreSQL StatefulSet with a persistent volume. Kubernetes autoscaling is configured for 2-10 API pods at a 70% CPU target. The PostgreSQL instance remains one pod; the API replicas share its database.

```powershell
minikube start --cpus=4 --memory=6144
minikube addons enable metrics-server

kubectl create secret generic product-db-credentials `
  --from-literal=username=eshop `
  --from-literal=password=eshop-dev-password `
  --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/product-postgres.yaml
kubectl rollout status statefulset/postgres --timeout=180s
Get-Content load-test/seed-products.sql | kubectl exec -i statefulset/postgres -- psql -U eshop -d products

docker build -f src/services/product/product-api/Dockerfile -t product-api:3.1 src
minikube image load product-api:3.1

helm upgrade --install product helm/eshop/product-service `
  --set image.repository=product-api `
  --set image.tag=3.1 `
  --set image.pullPolicy=IfNotPresent `
  --set database.url='jdbc:postgresql://postgres:5432/products'

kubectl get hpa,pods,svc
kubectl port-forward svc/product-product-service 8080:80
```

Keep `kubectl port-forward` running, then open Swagger UI at `http://localhost:8080/swagger-ui/index.html`. Run the load test in another PowerShell window:

```powershell
$scriptPath = Join-Path (Get-Location) 'load-test'
docker run --rm --add-host=host.docker.internal:host-gateway `
  -e BASE_URL=http://host.docker.internal:8080 `
  -v "${scriptPath}:/scripts:ro" `
  grafana/k6 run /scripts/product-api.js
```

Watch the autoscaler in a third window with `kubectl get hpa -w`. Scaling requires the metrics-server add-on. If using a remote cluster instead of Minikube, push the image to a registry the cluster can access, and set `image.repository` to that registry path.

