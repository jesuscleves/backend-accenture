terraform {
  # Version minima de Terraform para aplicar esta infraestructura.
  required_version = ">= 1.5.0"

  required_providers {
    # Provider que permite crear recursos locales de Docker.
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0"
    }
  }
}

# Conexion al Docker local.
provider "docker" {}

# Red local para los recursos de la prueba.
resource "docker_network" "franchise" {
  name = var.network_name
}

# Volumen donde Mongo guarda sus datos.
resource "docker_volume" "mongo_data" {
  name = var.mongo_volume_name
}

# Imagen de Mongo que se descarga o reutiliza.
resource "docker_image" "mongo" {
  name         = var.mongo_image
  keep_locally = true
}

# Contenedor de Mongo creado como infraestructura local.
resource "docker_container" "mongo" {
  name  = var.mongo_container_name
  image = docker_image.mongo.image_id

  # Base de datos inicial creada por Mongo.
  env = [
    "MONGO_INITDB_DATABASE=${var.mongo_database}"
  ]

  # Puerto expuesto en la maquina local.
  ports {
    internal = 27017
    external = var.mongo_port
  }

  # Volumen para no perder datos al reiniciar el contenedor.
  volumes {
    volume_name    = docker_volume.mongo_data.name
    container_path = "/data/db"
  }

  # Red usada por este contenedor.
  networks_advanced {
    name = docker_network.franchise.name
  }
}
