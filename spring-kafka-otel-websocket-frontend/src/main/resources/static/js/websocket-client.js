var socket = new SockJS('http://localhost:8484/ws');
var stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
    console.log('Connected to WebSocket');

    stompClient.subscribe('/topic/data', function (data) {
        var message = JSON.parse(data.body);
        console.log('Received data from WebSocket: ' + message);
        
        // Update the HTML element with the received data
        document.getElementById('websocket-data').innerText = 'WebSocket Data: ' + message;
    });
});
