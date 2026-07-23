
package com.mcstorking.service;

import com.mcstorking.dto.StockItemDTO;
import com.mcstorking.dto.StockListDTO;
import com.mcstorking.entity.StockItem;
import com.mcstorking.entity.StockList;
import com.mcstorking.parser.MaterialListParser;
import com.mcstorking.repository.StockItemRepository;
import com.mcstorking.repository.StockListRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockService.class);

    private final StockListRepository stockListRepository;
    private final StockItemRepository stockItemRepository;
    private final MaterialListParser materialListParser;
    private final WebSocketBroadcastService webSocketBroadcastService;

    @Autowired
    public StockService(StockListRepository stockListRepository,
                        StockItemRepository stockItemRepository,
                        MaterialListParser materialListParser,
                        WebSocketBroadcastService webSocketBroadcastService) {
        this.stockListRepository = stockListRepository;
        this.stockItemRepository = stockItemRepository;
        this.materialListParser = materialListParser;
        this.webSocketBroadcastService = webSocketBroadcastService;
    }

    @Transactional(readOnly = true)
    public List<StockListDTO> getAllStockLists() {
        return stockListRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToStockListDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StockListDTO getStockListById(Long id) {
        StockList stockList = stockListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("StockList not found with id: " + id));
        return convertToStockListDTO(stockList);
    }

    @Transactional
    public StockListDTO createStockList(String name) {
        StockList stockList = new StockList();
        stockList.setName(name);
        StockList saved = stockListRepository.save(stockList);
        return convertToStockListDTO(saved);
    }

    @Transactional
    public void deleteStockList(Long id) {
        if (!stockListRepository.existsById(id)) {
            throw new RuntimeException("StockList not found with id: " + id);
        }
        stockListRepository.deleteById(id);
    }

    @Transactional
    public StockItemDTO updateStockItem(Long stockListId, Long itemId, Integer collected, String username) {
        StockItem item = stockItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("StockItem not found with id: " + itemId));
        
        if (!item.getStockList().getId().equals(stockListId)) {
            throw new RuntimeException("StockItem does not belong to specified StockList");
        }
        
        if (item.getClaimedBy() != null && !item.getClaimedBy().equals(username)) {
            throw new RuntimeException("该物品已被 " + item.getClaimedBy() + " 认领，无法修改");
        }
        
        item.setCollected(collected);
        StockItem saved = stockItemRepository.save(item);
        
        StockItemDTO dto = convertToStockItemDTO(saved);
        webSocketBroadcastService.broadcastStockItemUpdate(stockListId, dto);
        
        return dto;
    }

    @Transactional
    public void deleteStockItem(Long stockListId, Long itemId) {
        StockItem item = stockItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("StockItem not found with id: " + itemId));
        
        if (!item.getStockList().getId().equals(stockListId)) {
            throw new RuntimeException("StockItem does not belong to specified StockList");
        }
        
        stockItemRepository.delete(item);
    }

    @Transactional
    public StockListDTO importFromText(Long stockListId, String textContent) {
        StockList stockList = stockListRepository.findById(stockListId)
                .orElseThrow(() -> new RuntimeException("StockList not found with id: " + stockListId));
        
        stockList.getItems().clear();
        
        List<StockItem> parsedItems = materialListParser.parse(textContent);
        for (StockItem item : parsedItems) {
            stockList.addItem(item);
        }
        
        StockList saved = stockListRepository.save(stockList);
        logger.info("Imported {} items to StockList {}", parsedItems.size(), stockListId);
        
        return convertToStockListDTO(saved);
    }

    @Transactional
    public StockItemDTO addStockItem(Long stockListId, String itemName, Integer total) {
        StockList stockList = stockListRepository.findById(stockListId)
                .orElseThrow(() -> new RuntimeException("StockList not found with id: " + stockListId));
        
        StockItem item = new StockItem();
        item.setItemName(itemName);
        item.setTotal(total);
        item.setCollected(0);
        item.setMissing(total);
        item.setAvailable(0);
        
        stockList.addItem(item);
        StockItem saved = stockItemRepository.save(item);
        
        return convertToStockItemDTO(saved);
    }

    @Transactional
    public StockItemDTO claimStockItem(Long stockListId, Long itemId, String username) {
        StockItem item = stockItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("StockItem not found with id: " + itemId));
        
        if (!item.getStockList().getId().equals(stockListId)) {
            throw new RuntimeException("StockItem does not belong to specified StockList");
        }
        
        if (item.getClaimedBy() != null) {
            throw new RuntimeException("该物品已被 " + item.getClaimedBy() + " 认领");
        }
        
        item.setClaimedBy(username);
        item.setClaimedTime(java.time.LocalDateTime.now());
        StockItem saved = stockItemRepository.save(item);
        
        StockItemDTO dto = convertToStockItemDTO(saved);
        webSocketBroadcastService.broadcastStockItemUpdate(stockListId, dto);
        
        return dto;
    }

    @Transactional
    public StockItemDTO unclaimStockItem(Long stockListId, Long itemId, String username) {
        StockItem item = stockItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("StockItem not found with id: " + itemId));
        
        if (!item.getStockList().getId().equals(stockListId)) {
            throw new RuntimeException("StockItem does not belong to specified StockList");
        }
        
        if (item.getClaimedBy() == null) {
            throw new RuntimeException("该物品未被认领");
        }
        
        if (!item.getClaimedBy().equals(username)) {
            throw new RuntimeException("只能取消自己认领的物品");
        }
        
        item.setClaimedBy(null);
        item.setClaimedTime(null);
        StockItem saved = stockItemRepository.save(item);
        
        StockItemDTO dto = convertToStockItemDTO(saved);
        webSocketBroadcastService.broadcastStockItemUpdate(stockListId, dto);
        
        return dto;
    }

    @Transactional
    public StockListDTO completeAllItems(Long stockListId, String username) {
        StockList stockList = stockListRepository.findById(stockListId)
                .orElseThrow(() -> new RuntimeException("StockList not found with id: " + stockListId));
        
        for (StockItem item : stockList.getItems()) {
            if (item.getClaimedBy() == null || item.getClaimedBy().equals(username)) {
                item.setCollected(item.getTotal());
                stockItemRepository.save(item);
                
                StockItemDTO dto = convertToStockItemDTO(item);
                webSocketBroadcastService.broadcastStockItemUpdate(stockListId, dto);
            }
        }
        
        return convertToStockListDTO(stockList);
    }

    private StockListDTO convertToStockListDTO(StockList stockList) {
        StockListDTO dto = new StockListDTO();
        dto.setId(stockList.getId());
        dto.setName(stockList.getName());
        dto.setCreatedAt(stockList.getCreatedAt());
        dto.setItems(stockList.getItems().stream()
                .map(this::convertToStockItemDTO)
                .collect(Collectors.toList()));
        return dto;
    }

    private StockItemDTO convertToStockItemDTO(StockItem item) {
        StockItemDTO dto = new StockItemDTO();
        dto.setId(item.getId());
        dto.setItemName(item.getItemName());
        dto.setTotal(item.getTotal());
        dto.setCollected(item.getCollected());
        dto.setMissing(item.getMissing());
        dto.setAvailable(item.getAvailable());
        dto.setRemaining(item.getRemaining());
        dto.setProgress(item.getProgress());
        dto.setVersion(item.getVersion());
        dto.setClaimedBy(item.getClaimedBy());
        dto.setClaimedTime(item.getClaimedTime());
        return dto;
    }
}
