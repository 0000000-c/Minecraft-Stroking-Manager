package com.mcstorking.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimpleWebSocketHandler extends TextWebSocketHandler {

    private static final CopyOnWriteArrayList<WebSocketSession> sessions = new CopyOnWriteArrayList<>();
    private static final Map<String, String> onlineUsers = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        
        String username = "匿名用户-" + session.getId().substring(0, 8);
        onlineUsers.put(session.getId(), username);
        session.getAttributes().put("username", username);
        
        System.out.println("WebSocket connection established: " + session.getId());
        broadcastOnlineUsers();
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            JsonNode jsonNode = objectMapper.readTree(message.getPayload());
            String type = jsonNode.has("type") ? jsonNode.get("type").asText() : "";
            
            if ("identify".equals(type) && jsonNode.has("username")) {
                String username = jsonNode.get("username").asText();
                String oldUsername = onlineUsers.get(session.getId());
                
                onlineUsers.put(session.getId(), username);
                session.getAttributes().put("username", username);
                
                System.out.println("User identified: " + session.getId() + ", username: " + username);
                broadcastOnlineUsers();
                return;
            }
        } catch (Exception e) {
            System.out.println("Failed to parse WebSocket message: " + e.getMessage());
        }
        
        broadcast(message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        onlineUsers.remove(session.getId());
        
        System.out.println("WebSocket connection closed: " + session.getId());
        broadcastOnlineUsers();
    }

    public static void broadcast(String message) {
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static void broadcastOnlineUsers() {
        try {
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("type", "onlineUsers");
            payload.put("users", onlineUsers.values());
            
            String message = objectMapper.writeValueAsString(payload);
            broadcast(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getActiveConnections() {
        return sessions.size();
    }

    public static Map<String, String> getOnlineUsers() {
        return onlineUsers;
    }
}