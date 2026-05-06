variable "network_name" {
  description = "Docker network used by local resources."
  type        = string
  default     = "franchise-network"
}

variable "mongo_image" {
  description = "Mongo image used for local persistence."
  type        = string
  default     = "mongo:7.0"
}

variable "mongo_container_name" {
  description = "Mongo container name."
  type        = string
  default     = "franchise-mongodb-iac"
}

variable "mongo_volume_name" {
  description = "Docker volume for Mongo data."
  type        = string
  default     = "franchise-mongo-data"
}

variable "mongo_database" {
  description = "Database name used by the API."
  type        = string
  default     = "franchise_db"
}

variable "mongo_port" {
  description = "Local port exposed by Mongo."
  type        = number
  default     = 28017
}
