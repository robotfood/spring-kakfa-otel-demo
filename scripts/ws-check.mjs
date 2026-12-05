// Subscribes to the websocket service over STOMP and waits for a message containing the marker.
const marker = process.argv[2]
const ws = new WebSocket('ws://localhost:8093/ws/websocket')
const frame = (command, headers) => `${command}\n${Object.entries(headers).map(([k, v]) => `${k}:${v}`).join('\n')}\n\n\0`
const fail = (why) => { console.error(`FAIL: websocket: ${why}`); process.exit(1) }
setTimeout(() => fail('no push containing the marker within 60s'), 60000)
ws.onopen = () => ws.send(frame('CONNECT', { 'accept-version': '1.2', host: 'localhost' }))
ws.onerror = () => fail('connection error')
ws.onmessage = ({ data }) => {
  if (data.startsWith('CONNECTED')) {
    ws.send(frame('SUBSCRIBE', { id: '0', destination: '/topic/data' }))
    console.log('SUBSCRIBED')
  } else if (data.startsWith('MESSAGE') && data.includes(marker)) {
    console.log('websocket pushed the published message')
    process.exit(0)
  }
}
