package com.mcstorking.service;

import com.mcstorking.config.SimpleWebSocketHandler;
import com.mcstorking.dto.StockItemDTO;
import com.mcstorking.dto.StockItemUpdateMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebSocketBroadcastService {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketBroadcastService.class);

    private final ObjectMapper objectMapper;

    public WebSocketBroadcastService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void broadcastStockItemUpdate(Long stockListId, StockItemDTO item) {
        try {
            StockItemUpdateMessage message = new StockItemUpdateMessage(stockListId, item);
            String json = objectMapper.writeValueAsString(message);
            
            logger.info("Broadcasting update for stockListId={}, itemId={}, collected={}", 
                    stockListId, item.getId(), item.getCollected());
            
            SimpleWebSocketHandler.broadcast(json);
        } catch (Exception e) {
            logger.error("Failed to broadcast update", e);
        }
    }
}