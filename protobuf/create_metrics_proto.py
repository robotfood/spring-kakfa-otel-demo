from opentelemetry.proto.metrics.v1.metrics_pb2 import Metric, ResourceMetrics, ScopeMetrics, NumberDataPoint, Gauge
from opentelemetry.proto.common.v1.common_pb2 import KeyValue, AnyValue
from opentelemetry.proto.resource.v1.resource_pb2 import Resource
from google.protobuf.timestamp_pb2 import Timestamp
import grpc
import time
from opentelemetry.proto.collector.metrics.v1.metrics_service_pb2_grpc import MetricsServiceStub
from opentelemetry.proto.collector.metrics.v1.metrics_service_pb2 import ExportMetricsServiceRequest

def create_timestamp():
    ts = Timestamp()
    ts.FromMilliseconds(int(time.time() * 1000))
    return ts

def create_metric(name, value, description):
    # Create a number data point
    data_point = NumberDataPoint()
    data_point.time_unix_nano = int(time.time() * 1e9)
    data_point.as_double = value
    
    # Add attributes/labels
    attribute = KeyValue()
    attribute.key = "service"
    attribute.value.string_value = "demo-service"
    data_point.attributes.append(attribute)

    # Create the metric
    metric = Metric()
    metric.name = name
    metric.description = description
    metric.gauge.data_points.append(data_point)

    return metric

def export_metrics():
    # Create channel and stub
    channel = grpc.insecure_channel('localhost:4317')
    stub = MetricsServiceStub(channel)

    # Create resource
    resource = Resource()
    resource.attributes.append(
        KeyValue(key="service.name", 
                value=AnyValue(string_value="python-proto-metrics-demo"))
    )

    # Create metrics
    metrics = []
    
    # Add a sample gauge metric
    metrics.append(create_metric(
        name="demo_metric",
        value=42.0,
        description="A demo metric using protobuf directly"
    ))

    # Create scope metrics
    scope_metrics = ScopeMetrics()
    scope_metrics.metrics.extend(metrics)

    # Create resource metrics
    resource_metrics = ResourceMetrics()
    resource_metrics.resource.CopyFrom(resource)
    resource_metrics.scope_metrics.append(scope_metrics)

    # Create export request
    request = ExportMetricsServiceRequest()
    request.resource_metrics.append(resource_metrics)

    try:
        # Export metrics
        response = stub.Export(request)
        print("Metrics exported successfully")
    except grpc.RpcError as e:
        print(f"Failed to export metrics: {e}")

if __name__ == "__main__":
    while True:
        export_metrics()
        time.sleep(1)  # Export every second