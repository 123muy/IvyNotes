package org.example.ivynotes.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.security.JwtUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 消息处理器 */
@Slf4j
@Component
public class MessageHandler extends TextWebSocketHandler {

    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;

    /** userId -> Session 映射 */
    private static final Map<Long, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public MessageHandler(JwtUtils jwtUtils, ObjectMapper objectMapper) {
        this.jwtUtils = jwtUtils;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 从 URL 参数中提取 token
        String token = extractToken(session);
        if (token != null && jwtUtils.validateToken(token)) {
            Long userId = jwtUtils.getUserIdFromToken(token);
            sessions.put(userId, session);
            log.info("WebSocket连接建立: userId={}", userId);
        } else {
            try { session.close(); } catch (IOException ignored) {}
            log.warn("WebSocket连接被拒绝: token无效");
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 处理客户端消息（心跳等）
        log.debug("收到WebSocket消息: {}", message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.values().remove(session);
        log.info("WebSocket连接关闭: status={}", status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket传输错误", exception);
        sessions.values().remove(session);
    }

    /** 向指定用户发送消息*/
    public void sendToUser(Long userId, Object message) {
        WebSocketSession session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                log.error("WebSocket传输错误? userId={}", userId, e);
            }
        }
    }

    /** 向所有用户广播*/
    public void broadcast(Object message) {
        sessions.forEach((userId, session) -> sendToUser(userId, message));
    }

    private String extractToken(WebSocketSession session) {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        if (query != null && query.startsWith("token=")) {
            return query.substring(6);
        }
        return null;
    }
}

