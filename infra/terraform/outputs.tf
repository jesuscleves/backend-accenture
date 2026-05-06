output "mongodb_uri" {
  description = "URI to use in SPRING_MONGODB_URI."
  value       = "mongodb://localhost:${var.mongo_port}/${var.mongo_database}?directConnection=true"
}

output "mongodb_database" {
  description = "Database name to use in SPRING_MONGODB_DATABASE."
  value       = var.mongo_database
}
