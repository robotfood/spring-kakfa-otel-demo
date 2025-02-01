import random
import time
from locust import HttpUser, task, between

class QuickstartUser(HttpUser):

    @task(3)
    def test_journey_fast_json(self):
        payload = {
            "message": "test message " + str(random.randint(1, 1000))
        }
        self.client.post(
            "/api/v1/kafka/publish",
            json=payload,
            headers={"Content-Type": "application/json"}
        )