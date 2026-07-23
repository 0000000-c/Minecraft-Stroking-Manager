
package com.mcstorking.controller;

import com.mcstorking.dto.*;
import com.mcstorking.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StockController {

    private static final Logger logger = LoggerFactory.getLogger(StockController.class);

    private final StockService stockService;

    @Autowired
    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/stockLists")
    public ResponseEntity<List<StockListDTO>> getAllStockLists() {
        logger.info("GET /api/stockLists");
        return ResponseEntity.ok(stockService.getAllStockLists());
    }

    @GetMapping("/stockLists/{id}")
    public ResponseEntity<StockListDTO> getStockListById(@PathVariable Long id) {
        logger.info("GET /api/stockLists/{}", id);
        return ResponseEntity.ok(stockService.getStockListById(id));
    }

    @PostMapping("/stockLists")
    public ResponseEntity<StockListDTO> createStockList(@RequestBody CreateStockListRequest request) {
        logger.info("POST /api/stockLists - name: {}", request.getName());
        return ResponseEntity.ok(stockService.createStockList(request.getName()));
    }

    @DeleteMapping("/stockLists/{id}")
    public ResponseEntity<Void> deleteStockList(@PathVariable Long id) {
        logger.info("DELETE /api/stockLists/{}", id);
        stockService.deleteStockList(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/stockLists/{stockListId}/items/{itemId}")
    public ResponseEntity<StockItemDTO> updateStockItem(
            @PathVariable Long stockListId,
            @PathVariable Long itemId,
            @RequestBody UpdateStockItemRequest request,
            @RequestHeader(value = "X-Username", required = false) String username) {
        logger.info("PUT /api/stockLists/{}/items/{} - collected: {}, username: {}", 
                stockListId, itemId, request.getCollected(), username);
        return ResponseEntity.ok(stockService.updateStockItem(stockListId, itemId, request.getCollected(), username));
    }

    @PostMapping("/stockLists/{stockListId}/items/{itemId}/claim")
    public ResponseEntity<StockItemDTO> claimStockItem(
            @PathVariable Long stockListId,
            @PathVariable Long itemId,
            @RequestHeader(value = "X-Username", required = false) String username) {
        logger.info("POST /api/stockLists/{}/items/{}/claim - username: {}", 
                stockListId, itemId, username);
        return ResponseEntity.ok(stockService.claimStockItem(stockListId, itemId, username));
    }

    @PostMapping("/stockLists/{stockListId}/items/{itemId}/unclaim")
    public ResponseEntity<StockItemDTO> unclaimStockItem(
            @PathVariable Long stockListId,
            @PathVariable Long itemId,
            @RequestHeader(value = "X-Username", required = false) String username) {
        logger.info("POST /api/stockLists/{}/items/{}/unclaim - username: {}", 
                stockListId, itemId, username);
        return ResponseEntity.ok(stockService.unclaimStockItem(stockListId, itemId, username));
    }

    @DeleteMapping("/stockLists/{stockListId}/items/{itemId}")
    public ResponseEntity<Void> deleteStockItem(
            @PathVariable Long stockListId,
            @PathVariable Long itemId) {
        logger.info("DELETE /api/stockLists/{}/items/{}", stockListId, itemId);
        stockService.deleteStockItem(stockListId, itemId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/stockLists/{stockListId}/import")
    public ResponseEntity<StockListDTO> importFromText(
            @PathVariable Long stockListId,
            @RequestBody ImportRequest request) {
        logger.info("POST /api/stockLists/{}/import", stockListId);
        return ResponseEntity.ok(stockService.importFromText(stockListId, request.getTextContent()));
    }

    @PostMapping("/stockLists/{stockListId}/items")
    public ResponseEntity<StockItemDTO> addStockItem(
            @PathVariable Long stockListId,
            @RequestBody StockItemDTO request) {
        logger.info("POST /api/stockLists/{}/items - itemName: {}, total: {}", 
                stockListId, request.getItemName(), request.getTotal());
        return ResponseEntity.ok(stockService.addStockItem(stockListId, request.getItemName(), request.getTotal()));
    }

    @PostMapping("/stockLists/{stockListId}/complete-all")
    public ResponseEntity<StockListDTO> completeAllItems(
            @PathVariable Long stockListId,
            @RequestHeader(value = "X-Username", required = false) String username) {
        logger.info("POST /api/stockLists/{}/complete-all - username: {}", stockListId, username);
        return ResponseEntity.ok(stockService.completeAllItems(stockListId, username));
    }
}
