
package com.mcstorking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "stock_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_list_id", nullable = false)
    private StockList stockList;

    @Column(name = "item_name", nullable = false)
    private String itemName;

    @Column(name = "total", nullable = false)
    private Integer total;

    @Column(name = "collected", nullable = false)
    private Integer collected;

    @Column(name = "missing")
    private Integer missing;

    @Column(name = "available")
    private Integer available;

    @Column(name = "claimed_by")
    private String claimedBy;

    @Column(name = "claimed_time")
    private java.time.LocalDateTime claimedTime;

    @Version
    @Column(name = "version")
    private Long version;

    @Transient
    public Integer getRemaining() {
        return total - collected;
    }

    @Transient
    public Double getProgress() {
        if (total == 0) return 0.0;
        return (collected * 100.0) / total;
    }
}
