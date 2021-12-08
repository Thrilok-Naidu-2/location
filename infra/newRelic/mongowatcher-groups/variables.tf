variable "service"{
    type = string
}

variable "application"{
    type = string
}

variable "env"{
    type = string
}

variable "jiraAuth" {
    type = string
    sensitive   = true
}

locals {
    filter_service = "app='location-groups-mongowatcher-${var.env}' AND namespace_name='esi-${var.env}'"
    filter_ext_service = "app='${var.service}-extractor-groups' AND namespace_name='esi-${var.env}'"
}
