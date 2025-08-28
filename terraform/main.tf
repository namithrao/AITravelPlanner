locals {
  fn_architecture      = "arm64"
  jwt_signature_secret = "jwt-signature-secret"
}

# Firebase configuration
variable "firebase_project_id" {
  description = "Firebase project ID"
  type        = string
  default     = "aitravelagent-5211d"
}

# Spring Boot service configuration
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

module "mcp_server" {
  source                      = "./modules/mcp-server"
  fn_architecture             = local.fn_architecture
  jwt_signature_secret        = local.jwt_signature_secret
  spring_boot_service_url     = var.spring_boot_service_url
  spring_boot_service_enabled = var.spring_boot_service_enabled
}

module "agent_dependencies" {
  source = "./modules/agent-dependencies"
}

module "agent" {
  source                   = "./modules/agent"
  fn_architecture          = local.fn_architecture
  fn_dependecies_layer_arn = module.agent_dependencies.dependencies_layer_arn
  jwt_signature_secret     = local.jwt_signature_secret
  mcp_endpoint             = module.mcp_server.mcp_endpoint
  firebase_project_id      = var.firebase_project_id
}

output "outputs_map" {
  value = tomap({
    firebase_project_id : var.firebase_project_id,
    mcp_endpoint : module.mcp_server.mcp_endpoint,
    agent_endpoint : module.agent.agent_endpoint,
    spring_boot_service_url : var.spring_boot_service_url,
    spring_boot_service_enabled : var.spring_boot_service_enabled
  })
  sensitive = true
}
