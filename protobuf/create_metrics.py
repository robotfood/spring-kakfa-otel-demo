from opentelemetry import metrics
from opentelemetry.sdk.resources import Resource
from opentelemetry.sdk.metrics import MeterProvider
from opentelemetry.sdk.metrics.export import PeriodicExportingMetricReader
from opentelemetry.exporter.otlp.proto.grpc.metric_exporter import OTLPMetricExporter
import time
import random

# Configure the resource
resource = Resource(attributes={
    "service.name": "python-metrics-demo",
    "service.version": "1.0.0",
    "deployment.environment": "demo"
})

# Initialize the OTLP exporter for metrics
metric_exporter = OTLPMetricExporter(
    endpoint="http://localhost:4317"  # Default OTEL collector endpoint
)

# Create a metric reader
metric_reader = PeriodicExportingMetricReader(
    exporter=metric_exporter,
    export_interval_millis=1000  # Export metrics every second
)

# Set up the meter provider
provider = MeterProvider(resource=resource, metric_readers=[metric_reader])
metrics.set_meter_provider(provider)

# Get a meter
meter = metrics.get_meter(__name__)

def create_instruments():
    # Create a counter
    request_counter = meter.create_counter(
        name="request_count",
        description="Counts the number of requests",
        unit="1"
    )

    # Create a histogram
    response_time = meter.create_histogram(
        name="response_time",
        description="Response time of requests",
        unit="ms"
    )

    # Create an up-down counter
    active_requests = meter.create_up_down_counter(
        name="active_requests",
        description="Number of active requests",
        unit="1"
    )

    return request_counter, response_time, active_requests

def perform_work():
    request_counter, response_time, active_requests = create_instruments()

    # Simulate some work and record metrics
    for i in range(5):
        # Increment request counter
        request_counter.add(1, {"endpoint": "/api/demo"})

        # Simulate varying response times
        latency = random.uniform(0.1, 0.5)
        response_time.record(latency * 1000, {"endpoint": "/api/demo"})  # Convert to ms

        # Update active requests
        active_requests.add(1, {"endpoint": "/api/demo"})
        time.sleep(1)
        active_requests.add(-1, {"endpoint": "/api/demo"})

if __name__ == "__main__":
    perform_work()
    # Keep the program running to allow metrics to be exported
    time.sleep(2)