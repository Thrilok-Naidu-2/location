# List required Alerts->conditions/widgets
locals {

  alerts = {

    "ERROR at Extractor" = {
      title       = "ERROR at Extractor"
      widget_type = "widget_line"
      query       = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

    "Mismatch in SAP Site Code and International location Number at  ${var.service} Extractor" = {
      title       = "Mismatch in SAP Site Code and International location Number at  ${var.service} Extractor"
      widget_type = "widget_line"
      query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%are different for the given message%' facet message SINCE 1 day ago TIMESERIES"
      description = "{{tag.message}}"
      channels = {
        prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

    "EAN-13 CheckSum validation failed" = {
        title = "EAN-13 CheckSum validation failed"
        widget_type = "widget_line"
        query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE 'EAN-13 CheckSum validation failed for GLN%with given check digit%for the SapSiteCode%. Expected check digit is -%' facet message SINCE 1 day ago TIMESERIES"
        description = "{{tag.message}}"
        channels = {
            prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
        }
    }

    "Invalid GLN" = {
        title = "Invalid GLN"
        widget_type = "widget_line"
        query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE 'Found invalid GLN for the SapSiteCode%. intlLocNo1 is%intlLocNo2 is%intLocNoInd is%' facet message SINCE 1 day ago TIMESERIES"
        description = "{{tag.message}}"
        channels = {
            prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
        }
    }
    "GLN Updated" = {
            title = "GLN Updated"
            widget_type = "widget_line"
            query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE 'GLN of site % updated from % to %, which may break downstream systems' facet message SINCE 1 day ago TIMESERIES"
            description = "{{tag.message}}"
            channels = {
                prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
            }
        }
    "Invalid sapSiteCode" = {
            title = "Invalid sapSiteCode"
            widget_type = "widget_line"
            query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE 'sapSiteCode % is invalid for the given message' facet message SINCE 1 day ago TIMESERIES"
            description = "{{tag.message}}"
            channels = {
                prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
            }
    }
    "Error while performing EAN-13 validation" = {
            title = "Error while performing EAN-13 validation"
            widget_type = "widget_line"
            query       = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND level='WARN' AND message LIKE 'Error while performing EAN-13 validation with check digit % for intLocNoc1 % and intLocNoc2 %' facet message SINCE 1 day ago TIMESERIES"
            description = "{{tag.message}}"
            channels = {
                prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-esdataservcies@mnscorp.onmicrosoft.com"
            }
        }


  }

}
