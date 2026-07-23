
package com.mcstorking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stock_lists")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "stockList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void addItem(StockItem item) {
        items.add(item);
        item.setStockList(this);
    }

    public void removeItem(StockItem item) {
        items.remove(item);
        item.setStockList(null);
    }
}
