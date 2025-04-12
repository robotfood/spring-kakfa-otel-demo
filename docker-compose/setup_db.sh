#!/bin/bash
HOSTPARAMS="--host=roach:26257 --insecure"

sleep 5

SQL="/cockroach/cockroach.sh sql $HOSTPARAMS"

$SQL -e "CREATE DATABASE testdb;"
$SQL -d testdb -e "CREATE TABLE kafka_message (
    message_id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    topic VARCHAR(255),
    message_body TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);"

$SQL -d testdb -e "CREATE TABLE updates (
    topic VARCHAR(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);"

# Once configured, you can verify traces using:
# From the container shell;
# /cockroach/cockroach.sh sql --host=roach:26257 --insecure
# SELECT trace_id, operation, duration FROM [SHOW TRACES FOR SESSION];

# $SQL -e "SET CLUSTER SETTING trace.opentelemetry.collector='otel-collector:4317';"
# $SQL -e "SET CLUSTER SETTING sql.trace.log_statement_execute=on;"
# $SQL -e "SET CLUSTER SETTING sql.trace.sampling.rate = 1.0;"
# $SQL -e "SET tracing=on;"