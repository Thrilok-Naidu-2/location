# List required Alerts->conditions/widgets
locals {

  alerts = {

    "ERROR at Mongowatcher" = {
      title = "ERROR at Mongowatcher"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      description = "ERROR at Mongowatcher"
      channels = {
        dev = "gratia.panakal@mnscorp.net"
        stage = "gratia.panakal@mnscorp.net"
        prod = "gratia.panakal@mnscorp.net"
      }
    }
    "Event Reconciliation Mismatch" = {
      title = "Event Reconciliation Mismatch"
      query = "SELECT count(*) as mismatch  FROM (FROM Log SELECT filter(count(*), WHERE ${local.filter_ext_service} AND level='INFO' AND message IN ('New Location saved successfully', 'Existing Location updated successfully')) as count1, filter(count(*), WHERE ${local.filter_service} AND message LIKE 'Event with resume token%') as count2  facet namespace_name) WHERE count2!=count1 SINCE 1 day ago TIMESERIES"
      description = "Event Reconciliation Mismatch"
      aggregation_window = 300
      threshold_duration = 1800
      value_function = "single_value"
      channels = {
        dev = "gratia.panakal@mnscorp.net"
        stage = "gratia.panakal@mnscorp.net"
        prod = "gratia.panakal@mnscorp.net"
      }
    }
  }
}
