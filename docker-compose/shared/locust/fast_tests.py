import random
import time
from locust import HttpUser, task, between


class QuickstartUser(HttpUser):

    wait_time = between(1, 5)

    @task
    def test_journey_fast(self):
        delay = random.randint(0, 75)
        self.client.get("/kafka/publish?message=abc123&delay=" + str(delay))
