# API de franquicias

API reactiva en Spring Boot para manejar franquicias, sucursales, productos maestros e inventario por sucursal.

## Tecnologias

- Java 21
- Spring Boot WebFlux
- MongoDB reactivo
- Maven
- Docker
- Terraform para levantar MongoDB local como infraestructura

## Variables

La aplicacion no tiene credenciales fijas. Se configura con variables:

| Variable | Valor por defecto |
| --- | --- |
| `API_PORT` | `8090`, puerto publicado por Docker para la API |
| `SERVER_PORT` | `8080`, puerto interno de la aplicacion |
| `MONGO_PORT` | `28017`, puerto publicado por Docker para Mongo |
| `SPRING_MONGODB_URI` | `mongodb://localhost:27017/franchise_db?directConnection=true` |
| `SPRING_MONGODB_DATABASE` | `franchise_db` |
| `LOG_LEVEL` | `INFO` |

Tambien acepta `SPRING_DATA_MONGODB_URI`, `SPRING_DATA_MONGODB_DATABASE`, `MONGO_URI` y `MONGO_DATABASE`.

El archivo `.env.example` usa `28017` porque es el puerto publicado por Mongo cuando se levanta con Docker o Terraform.

## Ejecucion con Docker

```bash
docker compose up --build
```

La API queda disponible en:

```text
http://localhost:8090
```

En Docker Compose, la API se publica como `localhost:8090` y Mongo como `localhost:28017` para evitar choques con servicios locales en `8080` o `27017`. Dentro de Docker la API usa `mongodb://mongodb:27017/franchise_db?directConnection=true`.

Para detener los contenedores:

```bash
docker compose down -v
```

## Pruebas

Si tienes Maven instalado:

```bash
mvn test
```

Si no tienes Maven instalado, puedes correr las pruebas con Docker:

```bash
docker run --rm -v "${PWD}:/workspace" -w /workspace maven:3.9.9-eclipse-temurin-21 mvn test
```

## Mongo con Terraform

```bash
cd infra/terraform
terraform init
terraform apply -auto-approve
terraform output mongodb_uri
```

Luego ejecuta la aplicacion usando el valor de `mongodb_uri` en `SPRING_MONGODB_URI`.

## Rutas

| Metodo | Ruta | Descripcion |
| --- | --- | --- |
| `GET` | `/api/franchises` | Listar franquicias |
| `POST` | `/api/franchises` | Crear una franquicia |
| `GET` | `/api/franchises/{franchiseId}` | Consultar una franquicia |
| `PATCH` | `/api/franchises/{franchiseId}/name` | Actualizar el nombre de la franquicia |
| `GET` | `/api/franchises/{franchiseId}/branches` | Listar sucursales de una franquicia |
| `POST` | `/api/franchises/{franchiseId}/branches` | Agregar una sucursal |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/name` | Actualizar el nombre de la sucursal |
| `GET` | `/api/franchises/{franchiseId}/products` | Listar productos maestros de una franquicia |
| `POST` | `/api/franchises/{franchiseId}/products` | Crear un producto maestro |
| `PATCH` | `/api/franchises/{franchiseId}/products/{productId}/name` | Actualizar el nombre del producto maestro |
| `GET` | `/api/franchises/{franchiseId}/branches/{branchId}/products` | Listar productos de una sucursal |
| `POST` | `/api/franchises/{franchiseId}/branches/{branchId}/products` | Asignar un producto maestro a una sucursal |
| `DELETE` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | Eliminar un producto |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Actualizar el stock |
| `GET` | `/api/franchises/{franchiseId}/top-stock-products` | Consultar el producto con mas stock por sucursal |

## Modelo de datos

La solucion separa el catalogo maestro del inventario:

```text
franchises
  id
  name

branches
  id
  franchiseId
  name

products
  id
  franchiseId
  name

branch_inventory
  id
  franchiseId
  branchId
  productId
  stock
```

El producto vive una sola vez en `products`. La disponibilidad y el stock viven en `branch_inventory`, porque cada sucursal puede tener cantidades diferentes.

## Ejemplos

Crear una franquicia:

```bash
curl -X POST http://localhost:8090/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name":"Tienda Tech"}'
```

Listar franquicias:

```bash
curl http://localhost:8090/api/franchises
```

Consultar una franquicia:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}
```

Agregar una sucursal:

```bash
curl -X POST http://localhost:8090/api/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name":"Sucursal Norte"}'
```

Listar sucursales de una franquicia:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}/branches
```

Crear producto maestro:

```bash
curl -X POST http://localhost:8090/api/franchises/{franchiseId}/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Portatil"}'
```

Listar productos maestros:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}/products
```

Asignar producto maestro a una sucursal:

```bash
curl -X POST http://localhost:8090/api/franchises/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"productId":"productId","stock":15}'
```

Listar productos de una sucursal:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}/branches/{branchId}/products
```

Actualizar el stock:

```bash
curl -X PATCH http://localhost:8090/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":25}'
```

Consultar el producto con mas stock por sucursal:

```bash
curl http://localhost:8090/api/franchises/{franchiseId}/top-stock-products
```

Respuesta:

```json
[
  {
    "branchId": "id-sucursal",
    "branchName": "Sucursal Norte",
    "productId": "id-producto",
    "productName": "Portatil",
    "stock": 25
  }
]
```

## Estructura del proyecto

```text
src/main/java/com/franchise
  application
    franchise       reglas para franquicias
    branch          reglas para sucursales
    product         reglas para productos maestros
    inventory       reglas para inventario por sucursal
  domain
    model           modelos limpios del negocio
    port            contratos que no dependen de Mongo
    exception       errores del negocio
  infrastructure
    mongodb
      document      documentos separados por coleccion
      repository    repositorios reactivos de Spring Data
      adapter       adaptadores que cumplen los puertos
      mapper        conversion entre documentos y dominio
    rest
      dto           records agrupados por recurso
      *Controller   endpoints separados por documento
```
