from opentelemetry import trace
from opentelemetry.sdk.resources import Resource
from opentelemetry.sdk.trace import TracerProvider
from opentelemetry.sdk.trace.export import BatchSpanProcessor
from opentelemetry.exporter.otlp.proto.grpc.trace_exporter import OTLPSpanExporter
from opentelemetry.trace.propagation.tracecontext import TraceContextTextMapPropagator
import time

# Configure the tracer
resource = Resource(attributes={
    "service.name": "python-demo-service",
    "service.version": "1.0.0",
    "deployment.environment": "demo"
})

# Initialize the OTLP exporter
otlp_exporter = OTLPSpanExporter(
    endpoint="http://localhost:4317"  # Default OTEL collector endpoint
)

# Set up the trace provider
provider = TracerProvider(resource=resource)
processor = BatchSpanProcessor(otlp_exporter)
provider.add_span_processor(processor)
trace.set_tracer_provider(provider)

# Get a tracer
tracer = trace.get_tracer(__name__)

def perform_work():
    with tracer.start_as_current_span("main_operation") as main_span:
        main_span.set_attribute("operation.name", "main_task")
        
        # Create a child span
        with tracer.start_span("sub_operation") as sub_span:
            sub_span.set_attribute("sub_operation.name", "subtask")
            time.sleep(1)  # Simulate some work
            sub_span.add_event("sub_operation_completed")

if __name__ == "__main__":
    perform_work()
    # Add small delay to ensure spans are exported
    time.sleep(2)