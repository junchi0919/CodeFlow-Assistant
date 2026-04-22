package com.example.codeflowbackend.config;

import com.example.codeflowbackend.handler.SmsWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket // 开启 WebSocket 支持
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private SmsWebSocketHandler smsWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册处理类，并指定路由为 /ws/code
        registry.addHandler(smsWebSocketHandler, "/ws/code")
                .setAllowedOrigins("*"); // 允许跨域，方便开发时本地插件连接
    }
}