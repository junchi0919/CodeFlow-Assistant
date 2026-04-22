package com.example.codeflowbackend.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SmsWebSocketHandler extends TextWebSocketHandler {

    // 重点：必须使用 ConcurrentHashMap 保证多线程并发安全
    // 键(String) 是 clientId（自定义的设备配对码），值(WebSocketSession) 是浏览器的连接会话
    private static final Map<String, WebSocketSession> SESSION_MAP = new ConcurrentHashMap<>();

    /**
     * 1. 当电脑浏览器成功连接到后端时触发
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 假设电脑端连接的 URL 是 ws://127.0.0.1:8080/ws/code?clientId=my-macbook
        // 我们从 URL 中提取出 clientId
        String query = session.getUri().getQuery();
        String clientId = extractClientId(query);

        if (clientId != null) {
            SESSION_MAP.put(clientId, session);
            log.info("设备上线: {}, 当前在线设备数: {}", clientId, SESSION_MAP.size());
        }
    }

    /**
     * 2. 当电脑浏览器关闭或断开连接时触发（重点：必须清理资源，防止内存泄漏 OOM）
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String query = session.getUri().getQuery();
        String clientId = extractClientId(query);

        if (clientId != null) {
            SESSION_MAP.remove(clientId);
            log.info("设备下线: {}, 当前在线设备数: {}", clientId, SESSION_MAP.size());
        }
    }

    /**
     * 3. 供 Controller 调用的发送消息方法
     */
    public boolean pushToClient(String clientId, String code) {
        WebSocketSession session = SESSION_MAP.get(clientId);
        if (session != null && session.isOpen()) {
            try {
                // 将验证码包装成 JSON 格式发送给插件
                session.sendMessage(new TextMessage("{\"code\":\"" + code + "\"}"));
                log.info("成功推送验证码 {} 到设备 {}", code, clientId);
                return true;
            } catch (IOException e) {
                log.error("推送失败，设备: {}", clientId, e);
            }
        }
        log.warn("设备 {} 未在线或连接已关闭", clientId);
        return false;
    }

    // 简单的辅助方法：从 url 参数中解析 clientId
    private String extractClientId(String query) {
        if (query != null && query.contains("clientId=")) {
            return query.split("clientId=")[1].split("&")[0];
        }
        return null;
    }
}