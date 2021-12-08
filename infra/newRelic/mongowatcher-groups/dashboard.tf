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
        title = "Groups-extractor mongo update count"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_ext_service} AND level='INFO' AND message IN ('New GLN Location Group saved successfully.', 'Existing GLN Location Group updated successfully.', 'Existing GLN Location Group deleted successfully.') SINCE 1 day ago"
        column = 1
        row = 1
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Groups-mongowatcher events count"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND message LIKE 'Event with resume token%' SINCE 1 day ago"
        column = 7
        row = 1
        widget_height = 3
        widget_width = 3
      },
      {
        title = "GLN Location Group ids saved in Groups-extractor"
        widget_type = "widget_table"
        query = "FROM Log SELECT glnlocationGroupId WHERE ${local.filter_ext_service} AND message IN ('New GLN Location Group saved successfully.', 'Existing GLN Location Group updated successfully.', 'Existing GLN Location Group deleted successfully.') ORDER BY timestamp ASC SINCE 1 day ago"
        column = 1
        row = 6
        widget_height = 3
        widget_width = 6
      },
      {
        title = "GLN Location Group ids in Groups-mongowatcher"
        widget_type = "widget_table"
        query = "FROM Log SELECT capture(message, r'Event with resume token [A-Z|0-9]* for document Id (?P<glnlocationGroupId>[0-9]*).*published to offset[A-Z|a-z|0-9| ]*')  WHERE ${local.filter_service} AND message LIKE 'Event with resume token%' ORDER BY timestamp ASC since 1 day ago"
        column = 7
        row = 6
        widget_height = 3
        widget_width = 6
      }
    ]
  }
}
