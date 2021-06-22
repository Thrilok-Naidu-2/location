data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "Location WebService New Relic Channel"
  service = pagerduty_service.location-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "Location Extractor New Relic Channel"
  service = pagerduty_service.location-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "Location DataExtract New Relic Channel"
  service = pagerduty_service.location-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "Location JMSBridge New Relic Channel"
  service = pagerduty_service.location-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}
