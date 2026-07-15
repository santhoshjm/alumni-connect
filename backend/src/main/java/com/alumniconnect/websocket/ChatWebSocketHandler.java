package com.alumniconnect.websocket;

import com.alumniconnect.entity.Message;
import com.alumniconnect.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatService chatService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Map<String, String> queryParams = parseQueryParams(session.getUri());
        String userId = queryParams.get("userId");
        if (userId != null) {
            sessions.put(userId, session);
            System.out.println("WebSocket connection established for user ID: " + userId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        
        try {
            Map<String, Object> map = objectMapper.readValue(payload, Map.class);
            String chatRoomId = (String) map.get("chatRoomId");
            Long senderId = Long.valueOf(map.get("senderId").toString());
            String senderRole = (String) map.get("senderRole");
            String content = (String) map.get("content");
            String recipientId = map.get("recipientId") != null ? map.get("recipientId").toString() : null;

            Message savedMessage = chatService.saveMessage(chatRoomId, senderId, senderRole, content);

            if (recipientId != null) {
                WebSocketSession recipientSession = sessions.get(recipientId);
                if (recipientSession != null && recipientSession.isOpen()) {
                    Map<String, Object> responseMap = Map.of(
                            "senderId", senderId,
                            "senderName", map.get("senderName") != null ? map.get("senderName") : "User",
                            "content", content,
                            "chatRoomId", chatRoomId,
                            "timestamp", savedMessage.getTimestamp().toString()
                    );
                    recipientSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(responseMap)));
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing WebSocket text message: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.values().remove(session);
        System.out.println("WebSocket connection closed.");
    }

    private Map<String, String> parseQueryParams(URI uri) {
        if (uri == null || uri.getQuery() == null) {
            return Map.of();
        }
        Map<String, String> queryMap = new ConcurrentHashMap<>();
        String[] pairs = uri.getQuery().split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx > 0) {
                queryMap.put(pair.substring(0, idx), pair.substring(idx + 1));
            }
        }
        return queryMap;
    }
}
