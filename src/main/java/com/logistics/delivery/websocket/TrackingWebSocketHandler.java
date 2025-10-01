package com.logistics.delivery.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logistics.delivery.dto.response.TrackingResponse;
import com.logistics.delivery.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrackingWebSocketHandler extends TextWebSocketHandler {

    private final TrackingService trackingService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String trackingNumber = extractTrackingNumber(session);
        if (trackingNumber != null) {
            sessions.put(trackingNumber, session);
            log.info("WebSocket connection established for tracking: {}", trackingNumber);

            // Send initial tracking data
            sendTrackingUpdate(trackingNumber);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String trackingNumber = extractTrackingNumber(session);
        if (trackingNumber != null) {
            sessions.remove(trackingNumber);
            log.info("WebSocket connection closed for tracking: {}", trackingNumber);
        }
    }

    public void sendTrackingUpdate(String trackingNumber) {
        WebSocketSession session = sessions.get(trackingNumber);
        if (session != null && session.isOpen()) {
            try {
                TrackingResponse tracking = trackingService.trackDelivery(trackingNumber);
                String json = objectMapper.writeValueAsString(tracking);
                session.sendMessage(new TextMessage(json));
            } catch (Exception e) {
                log.error("Error sending tracking update: {}", e.getMessage());
            }
        }
    }

    private String extractTrackingNumber(WebSocketSession session) {
        String path = session.getUri().getPath();
        String[] parts = path.split("/");
        return parts.length > 0 ? parts[parts.length - 1] : null;
    }
}
