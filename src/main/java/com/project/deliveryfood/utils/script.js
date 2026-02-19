// 1. Настройка клиента
const client = new StompJs.Client({
    brokerURL: 'ws://localhost:8088/ws-delivery/websocket',
    // Добавьте эти параметры, чтобы минимизировать фоновую активность
    heartbeatIncoming: 0,
    heartbeatOutgoing: 0,
    // Если ошибка не исчезнет, попробуйте явно очистить обработчики
    onDebug: (msg) => console.log(msg)
});

const client = new StompJs.Client({
    brokerURL: 'ws://localhost:8088/ws-delivery/websocket', // Обратите внимание на /websocket
    debug: function (str) {
        console.log('STOMP Debug: ' + str);
    },
    reconnectDelay: 5000,
});

// 2. Что делать при успешном подключении
client.onConnect = (frame) => {
    console.log('✅ Connected: ' + frame);

    // ПОДПИСКА (аналог @SendTo)
    client.subscribe('/topic/courier-location', (message) => {
        const location = JSON.parse(message.body);
        console.log('📩 ПОЛУЧЕНЫ ДАННЫЕ ОТ СЕРВЕРА:', location);
        alert('Новые координаты: ' + location.lat + ', ' + location.lon);
    });

    // ОТПРАВКА (аналог @MessageMapping)
    console.log('📤 Отправка запроса...');
    client.publish({
        destination: '/api/courier/location',
        body: JSON.stringify({}) // Пустой объект, так как в Java методе нет параметров
    });
};

client.onStompError = (frame) => {
    console.error('❌ Ошибка протокола: ' + frame.headers['message']);
};

client.activate();