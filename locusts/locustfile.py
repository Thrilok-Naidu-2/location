from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

locationIds = []
locationNames = []
locationSapCodes = []


class DexTests(TaskSet):

    @task(1)
    def locations(self):
        lib.get_http_request(self.client, url="/api/locations/v1/dataextract")

    @task(1)
    def locations_times(self):
        lib.get_http_request(self.client, url="/api/locations/v1/times/dataextract")

    @task(1)
    def locations_groups(self):
        lib.get_http_request(self.client, url="/api/locations/v1/group/dataextract")


class WebTests(TaskSet):

    def on_start(self):
        self.listing()


    @task(1)
    def listing(self):
        response = lib.get_http_request(self.client, url="/api/locations/v1/listing")
        if locationIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["locations"]["listing"]["size"]):
                locationIds.append(parsed_response["locations"]["listing"]["content"][i]["locationId"])
                locationNames.append(parsed_response["locations"]["listing"]["content"][i]["locationName"])
                try:
                    locationSapCodes.append(parsed_response["locations"]["listing"]["content"][i]["sapSiteCode"])
                except KeyError:
                    continue

    @task(12)
    def location_details_id(self):
        lib.get_http_request(self.client, url="/api/locations/v1/id/" + random.choice(locationIds), name="/api/locations/v1/id/[id]")

    @task(2)
    def location_groups_id(self):
        lib.get_http_request(self.client, url="/api/locations/v1/locationgroup/" + random.choice(locationIds), name="/api/locations/v1/locationgroup/[id]")

    @task(2)
    def location_times_id(self):
        lib.get_http_request(self.client, url="/api/locations/v1/times/" + random.choice(locationIds), name="/api/locations/v1/times/[id]")

    @task(2)
    def location_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/locations/v1/ids", data=json.dumps({"locationId": locationIds}))

    @task(2)
    def location_details_post_sap_codes(self):
        lib.post_http_request(self.client, url="/api/locations/v1/details/sapSiteCodes", data=json.dumps({"sapSiteCode": locationSapCodes}))

    @task(2)
    def location_details_sap_code(self):
        lib.get_http_request(self.client, url="/api/locations/v1/details", params = {"sapSiteCode": random.choice(locationSapCodes)}, name="/api/locations/v1/details?[sapSiteCode]")

    @task(2)
    def location_search_name(self):
        # First 5 letters in the chosen name
        lib.get_http_request(self.client, url="/api/locations/v1/search", params={"locationName": random.choice(locationNames)[:5]}, name="/api/locations/v1/search?[name]")

    @task(2)
    def location_search_id(self):
        # last 4 numbers in the chosen Id
        lib.get_http_request(self.client, url="/api/locations/v1/search", params={"locationId": random.choice(locationIds)[-4:]}, name="/api/locations/v1/search?[id]")


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000