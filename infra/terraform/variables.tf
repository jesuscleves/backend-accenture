variable "network_name" {
  description = "Red de Docker usada por los recursos locales."
  type        = string
  default     = "franchise-network"
}

variable "mongo_image" {
  description = "Imagen de Mongo usada para la persistencia local."
  type        = string
  default     = "mongo:7.0"
}

variable "mongo_container_name" {
  description = "Nombre del contenedor de Mongo."
  type        = string
  default     = "franchise-mongodb-iac"
}

variable "mongo_volume_name" {
  description = "Volumen de Docker para los datos de Mongo."
  type        = string
  default     = "franchise-mongo-data"
}

variable "mongo_database" {
  description = "Nombre de la base de datos usada por la API."
  type        = string
  default     = "franchise_db"
}

variable "mongo_port" {
  description = "Puerto local expuesto por Mongo."
  type        = number
  default     = 28017
}
