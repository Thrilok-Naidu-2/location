from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


class DexTests(TaskSet):

    @task(1)
    def locations(self):
        lib.get_http_request(self.client, url="/api/locations/v1/dataextract")

    @task(1)
    def locations_times(self):
        lib.get_http_request(self.client, url="/api/locations/v1/dataextract/times")

    @task(1)
    def locations_groups(self):
        lib.get_http_request(self.client, url="/api/locations/v1/dataextract/groups")


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000