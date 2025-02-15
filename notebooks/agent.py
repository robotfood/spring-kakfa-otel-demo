import requests
import logging

# Set up logging configuration
logging.basicConfig(
    level=logging.DEBUG,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)

logger = logging.getLogger(__name__)

from ollama import ChatResponse, chat
MODEL_NAME='qwen2.5-coder:3b'
PROMETHEUS_URL='http://localhost:9090'
messages = [{'role': 'user', 'content': 'What can you query from Prometheus?'}]

# Define functions to be used as tools
def query_prometheus_targets() -> list:
    """
    Query the available targets of a Prometheus server.
    Returns:
        list: A list of targets
    """
    try:
        response = requests.get(f"{PROMETHEUS_URL}/api/v1/targets")
        if response.status_code == 200:
            response = response.json()
            
            if response.get('status') != 'success':
                logger.error(f"Failed to successfully retrieve targets. Status: {response.get('status')}")
                return []
            
            if 'data' not in response:
                logger.error(f"Failed to retrieve targets. Data not found in response.")
                return [] 
            
            if 'activeTargets' not in response['data']:
                logger.error(f"Failed to retrieve targets. No active targets not found in response.")
                return []
            
            list_of_targets = []
            for target in response['data']['activeTargets']:
                logger.debug("Found target: %s", target['discoveredLabels']['job'])
                list_of_targets.append(target)
            return list_of_targets
        else:
            logger.error(f"Failed to retrieve targets. Status code: {response.status_code}")
            return []
    except requests.RequestException as e:
        logger.error(f"An error occurred while querying Prometheus targets: {e}")
        return []
      
query_prometheus_targets_tool = {
  'type': 'function',
  'function': {
    'name': 'query_prometheus_targets',
    'description': 'Query the available targets of a Prometheus server.',
    'parameters': {
      'type': 'object',
    },
  },
}

# Function dictionary for the tools
available_functions = {
  'query_prometheus_targets': query_prometheus_targets,
}

response: ChatResponse = chat(
  MODEL_NAME,
  messages=messages,
  tools=[query_prometheus_targets_tool],
)

if response.message.tool_calls:
  # There may be multiple tool calls in the response
  for tool in response.message.tool_calls:
    # Ensure the function is available, and then call it
    if function_to_call := available_functions.get(tool.function.name):
      logger.info('Calling function: %s', tool.function.name)
      logger.info('Arguments: %s', tool.function.arguments)
      output = function_to_call(**tool.function.arguments)
      logger.info('Function output: %s', output)
    else:
      logger.warning('Function %s not found', tool.function.name)

# Only needed to chat with the model using the tool call results
if response.message.tool_calls:
  # Add the function response to messages for the model to use
  messages.append(response.message)
  messages.append({'role': 'tool', 'content': str(output), 'name': tool.function.name})

  # Get final response from model with function outputs
  final_response = chat(MODEL_NAME, messages=messages)
  logger.info('Final response: %s', final_response.message.content)

else:
  logger.info('No tool calls returned from model')