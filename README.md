# Franchise API

API reactiva en Spring Boot para manejar franquicias, sucursales y productos.

## Stack

- Java 21
- Spring Boot WebFlux
- MongoDB Reactive
- Maven
- Docker
- Terraform para levantar MongoDB local como infraestructura

## Variables

La aplicacion no tiene credenciales fijas. Se configura con variables:

| Variable | Default |
| --- | --- |
| `API_PORT` | `8090` for Docker API host port |
| `SERVER_PORT` | `8080` inside the app |
| `MONGO_PORT` | `28017` for Docker Mongo host port |
| `SPRING_MONGODB_URI` | `mongodb://localhost:27017/franchise_db?directConnection=true` |
| `SPRING_MONGODB_DATABASE` | `franchise_db` |
| `LOG_LEVEL` | `INFO` |

Tambien acepta `SPRING_DATA_MONGODB_URI`, `SPRING_DATA_MONGODB_DATABASE`, `MONGO_URI` y `MONGO_DATABASE`.

El `.env.example` usa `28017` porque es el puerto publicado por Mongo cuando se levanta con Docker o Terraform.

## Run with Docker

```bash
docker compose up --build
```

La API queda en:

```text
http://localhost:8090
```

En Docker Compose, la API se publica como `localhost:8090` y Mongo como `localhost:28017` para evitar choques con servicios locales en `8080` o `27017`. Dentro de Docker la API usa `mongodb://mongodb:27017/franchise_db?directConnection=true`.

## Run tests

Si tienes Maven instalado:

```bash
mvn test
```

Si no tienes Maven instalado, puedes correrlo con Docker:

```bash
docker run --rm -v "${PWD}:/workspace" -w /workspace maven:3.9.9-eclipse-temurin-21 mvn test
```

## Run only Mongo with Terraform

```bash
cd infra/terraform
terraform init
terraform apply -auto-approve
terraform output mongodb_uri
```

Luego ejecuta la aplicacion usando el valor de `mongodb_uri` en `SPRING_MONGODB_URI`.

## Endpoints

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/franchises` | Create franchise |
| `POST` | `/api/franchises/{franchiseId}/branches` | Add branch |
| `POST` | `/api/franchises/{franchiseId}/branches/{branchId}/products` | Add product |
| `DELETE` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | Delete product |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Update stock |
| `GET` | `/api/franchises/{franchiseId}/top-stock-products` | Top stock product by branch |
| `PATCH` | `/api/franchises/{franchiseId}/name` | Update franchise name |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/name` | Update branch name |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name` | Update product name |

## Examples

Create franchise:

```bash
curl -X POST http://localhost:8090/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name":"Tech Store"}'
```

Add branch:

```bash
curl -X POST http://localhost:8090/api/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name":"North Branch"}'
```

Add product:

```bash
curl -X POST http://localhost:8090/api/franchises/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","stock":15}'
```

Update stock:

```bash
curl -X PATCH http://localhost:8090/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":25}'
```

Get top stock product by branch:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}/top-stock-products
```

Response:

```json
[
  {
    "branchId": "branch-id",
    "branchName": "North Branch",
    "productId": "product-id",
    "productName": "Laptop",
    "stock": 25
  }
]
```

## Project structure

```text
src/main/java/com/franchise
  application       main use cases
  domain            business models, ports and errors
  infrastructure    MongoDB adapter and REST controllers
```
