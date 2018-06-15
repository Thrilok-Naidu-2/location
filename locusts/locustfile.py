from locust import HttpLocust, TaskSet, task
import json, random

locationIds = []
locationNames = []
locationSapCodes = []
headers = {"Authorization": "Basic bWZzOmRlbW8=", "Content-Type": "application/json"}


class DexTests(TaskSet):

    @task(1)
    def locations(self):
        response = self.client.get(url="/api/locations/v1/dataextract", headers=headers)

    @task(1)
    def locations_times(self):
        response = self.client.get(url="/api/locations/v1/times/dataextract", headers=headers)

    @task(1)
    def locations_groups(self):
        response = self.client.get(url="/api/locations/v1/group/dataextract", headers=headers)


class WebTests(TaskSet):

    def on_start(self):
        self.listing()

    @task(1)
    def listing(self):
        response = self.client.get(url="/api/locations/v1/listing", headers=headers)
        parsed_response = json.loads(response.content)
        for i in range(parsed_response["locations"]["listing"]["size"]):
            locationIds.append(parsed_response["locations"]["listing"]["content"][i]["locationId"])
            locationNames.append(parsed_response["locations"]["listing"]["content"][i]["locationName"])
            locationSapCodes.append(parsed_response["locations"]["listing"]["content"][i]["sapSiteCode"])

    @task(2)
    def location_details_id(self):
        response = self.client.get(url="/api/locations/v1/id/" + random.choice(locationIds), name="/api/locations/v1/id/[id]", headers=headers)

    @task(2)
    def location_groups_id(self):
        response = self.client.get(url="/api/locations/v1/locationgroup/" + random.choice(locationIds), name="/api/locations/v1/locationgroup/[id]", headers=headers)

    @task(2)
    def location_times_id(self):
        response = self.client.get(url="/api/locations/v1/times/" + random.choice(locationIds), name="/api/locations/v1/times/[id]", headers=headers)

    @task(2)
    def location_details_post_ids(self):
        response = self.client.post(url="/api/locations/v1/ids", data=json.dumps({"locationId": locationIds}), headers=headers)

    @task(2)
    def location_details_post_sap_codes(self):
        response = self.client.post(url="/api/locations/v1/details/sapSiteCodes", data=json.dumps({"sapSiteCode": locationSapCodes}), headers=headers)

    @task(2)
    def location_details_sap_code(self):
        response = self.client.get(url="/api/locations/v1/details", params = {"sapSiteCode": random.choice(locationSapCodes)}, name="/api/locations/v1/details?[sapSiteCode]", headers=headers)

    @task(2)
    def location_search_name(self):
        # First 5 letters in the chosen name
        response = self.client.get(url="/api/locations/v1/search", params={"locationName": random.choice(locationNames)[:5]}, name="/api/locations/v1/search?[name]", headers=headers)

    @task(2)
    def location_search_id(self):
        # last 4 numbers in the chosen Id
        response = self.client.get(url="/api/locations/v1/search", params={"locationId": random.choice(locationIds)[-4:]}, name="/api/locations/v1/search?[id]", headers=headers)


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 5000
    max_wait = 9000