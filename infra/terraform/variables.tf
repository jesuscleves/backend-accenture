variable "network_name" {
  # Nombre de la red Docker creada por Terraform.
  description = "Red de Docker usada por los recursos locales."
  type        = string
  default     = "franchise-network"
}

variable "mongo_image" {
  # Imagen usada para levantar Mongo.
  description = "Imagen de Mongo usada para la persistencia local."
  type        = string
  default     = "mongo:7.0"
}

variable "mongo_container_name" {
  # Nombre del contenedor para ubicarlo facil.
  description = "Nombre del contenedor de Mongo."
  type        = string
  default     = "franchise-mongodb-iac"
}

variable "mongo_volume_name" {
  # Nombre del volumen donde quedan los datos.
  description = "Volumen de Docker para los datos de Mongo."
  type        = string
  default     = "franchise-mongo-data"
}

variable "mongo_database" {
  # Base de datos que usara la API.
  description = "Nombre de la base de datos usada por la API."
  type        = string
  default     = "franchise_db"
}

variable "mongo_port" {
  # Puerto local de Mongo para no usar el 27017 ocupado.
  description = "Puerto local expuesto por Mongo."
  type        = number
  default     = 28017
}
