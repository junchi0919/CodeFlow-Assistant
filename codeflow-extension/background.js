const clientId = "test-macbook"; 
let ws = null;
let keepAliveInterval = null; // 用于存放定时器

function connectWebSocket() {
    ws = new WebSocket('ws://127.0.0.1:8080/ws/code?clientId=' + clientId);

    ws.onopen = () => {
        console.log("🔌 CodeFlow 2.0 已成功连接到后端！");
        
        // 【核心破解逻辑：心跳保活】
        // 每 25 秒给后端发送一次 "ping" 消息，告诉 Chrome "我还在工作，别杀我！"
        keepAliveInterval = setInterval(() => {
            if (ws && ws.readyState === WebSocket.OPEN) {
                ws.send(JSON.stringify({ action: "ping" }));
                console.log("💓 发送保活心跳...");
            }
        }, 25000); // 25000毫秒 = 25秒
    };

    ws.onmessage = (event) => {
        const data = JSON.parse(event.data);
        const code = data.code;
        
        // 过滤掉可能的其它消息，只处理带有验证码的消息
        if (!code) return; 
        
        console.log("📩 收到验证码:", code);

        // 保存并弹窗
        chrome.storage.local.set({ latestCode: code });
        chrome.notifications.create({
            type: "basic",
            iconUrl: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=", 
            title: "CodeFlow 助手",
            message: `收到验证码：${code}\n请点击浏览器右上角插件图标复制`,
            priority: 2
        });
    };

    ws.onclose = () => {
        console.log("❌ WebSocket 断开，准备重连...");
        // 断开时清理定时器，防止内存泄漏
        clearInterval(keepAliveInterval); 
        setTimeout(connectWebSocket, 5000);
    };
}

connectWebSocket();