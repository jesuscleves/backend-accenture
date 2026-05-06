output "mongodb_uri" {
  description = "URI para usar en SPRING_MONGODB_URI."
  value       = "mongodb://localhost:${var.mongo_port}/${var.mongo_database}?directConnection=true"
}

output "mongodb_database" {
  description = "Nombre de la base de datos para usar en SPRING_MONGODB_DATABASE."
  value       = var.mongo_database
}
