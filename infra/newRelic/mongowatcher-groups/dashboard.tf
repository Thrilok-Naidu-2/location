# List dashboard->page->widgets
locals {

  dashboard = {
    "Metrics" = [
      {
        title = "Logs from ${var.env}"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_service} SINCE 1 day ago TIMESERIES"
      }
    ]
    "Alerts" = values(local.alerts)
    "Event Reconciliation" = [
      {
        title = "Extractor-groups mongo update count"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_ext_service} AND level='INFO' AND message IN ('New GLN Location Group saved successfully.', 'Existing GLN Location Group updated successfully.', 'Existing GLN Location Group deleted successfully.') SINCE 1 day ago"
        column = 1
        row = 1
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Mongowatcher-groups events count"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND message LIKE 'Event with resume token%' SINCE 1 day ago"
        column = 7
        row = 1
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Location ids saved in Extractor-groups"
        widget_type = "widget_table"
        query = "FROM Log SELECT locationId WHERE ${local.filter_ext_service} AND message IN ('New GLN Location Group saved successfully.', 'Existing GLN Location Group updated successfully.', 'Existing GLN Location Group deleted successfully.') ORDER BY timestamp ASC SINCE 1 day ago"
        column = 1
        row = 6
        widget_height = 3
        widget_width = 6
      },
      {
        title = "Location ids in Mongowatcher-groups"
        widget_type = "widget_table"
        query = "FROM Log SELECT capture(message, r'Event with resume token [A-Z|0-9]* for document Id (?P<LocationId>[0-9]*).*published to offset[A-Z|a-z|0-9| ]*')  WHERE ${local.filter_service} AND message LIKE 'Event with resume token%' ORDER BY timestamp ASC since 1 day ago"
        column = 7
        row = 6
        widget_height = 3
        widget_width = 6
      }
    ]
  }
}
