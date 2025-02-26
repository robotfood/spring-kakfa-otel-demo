import pytest, requests
from unittest.mock import patch, Mock
from professor_glitch.src.professor_glitch.agent import query_prometheus_targets

@pytest.fixture
def successful_response():
    """Fixture for a successful Prometheus response"""
    return {
        "status": "success",
        "data": {
            "activeTargets": [
                {
                    "discoveredLabels": {
                        "job": "prometheus",
                        "__address__": "localhost:9090"
                    },
                    "labels": {
                        "instance": "localhost:9090",
                        "job": "prometheus"
                    },
                    "health": "up"
                },
                {
                    "discoveredLabels": {
                        "job": "kafka-producer",
                        "__address__": "producer:8080"
                    },
                    "labels": {
                        "instance": "producer:8080",
                        "job": "kafka-producer"
                    },
                    "health": "up"
                }
            ]
        }
    }

def test_successful_query(successful_response):
    """Test successful Prometheus target query"""
    with patch('requests.get') as mock_get:
        mock_get.return_value = Mock(
            status_code=200,
            json=lambda: successful_response
        )
        
        result = query_prometheus_targets()
        
        assert isinstance(result, list)
        assert len(result) == 2
        assert result[0]['discoveredLabels']['job'] == 'prometheus'
        assert result[1]['discoveredLabels']['job'] == 'kafka-producer'

def test_http_error():
    """Test handling of HTTP error"""
    with patch('requests.get') as mock_get:
        mock_get.return_value = Mock(status_code=404)
        
        result = query_prometheus_targets()
        assert result == []

def test_request_exception():
    """Test handling of request exception"""
    with patch('requests.get') as mock_get:
        mock_get.side_effect = requests.RequestException("Connection error")
        
        result = query_prometheus_targets()
        assert result == []

def test_invalid_response_format():
    """Test handling of invalid response format"""
    with patch('requests.get') as mock_get:
        mock_get.return_value = Mock(
            status_code=200,
            json=lambda: {"status": "error"}
        )
        
        result = query_prometheus_targets()
        assert result == []

def test_missing_data():
    """Test handling of missing data field"""
    with patch('requests.get') as mock_get:
        mock_get.return_value = Mock(
            status_code=200,
            json=lambda: {"status": "success"}
        )
        
        result = query_prometheus_targets()
        assert result == []

def test_empty_targets():
    """Test handling of empty targets list"""
    with patch('requests.get') as mock_get:
        mock_get.return_value = Mock(
            status_code=200,
            json=lambda: {
                "status": "success",
                "data": {
                    "activeTargets": []
                }
            }
        )
        
        result = query_prometheus_targets()
        assert result == []