variable "fn_architecture" {
  description = "Lambda function architecture (ARM64 or X86_64)"
  type        = string
  default     = "arm64"
}

variable "jwt_signature_secret" {
  description = "Secret used for JWT signature verification"
  type        = string
  default     = "jwt-signature-secret"
}

variable "spring_boot_service_url" {
  description = "URL of the Spring Boot vacation preferences service"
  type        = string
  default     = "https://vacation-preferences.onrender.com"
}

variable "spring_boot_service_enabled" {
  description = "Whether to enable Spring Boot service integration"
  type        = bool
  default     = true
}