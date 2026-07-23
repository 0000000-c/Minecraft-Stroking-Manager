
package com.mcstorking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockItemDTO {

    private Long id;
    private String itemName;
    private Integer total;
    private Integer collected;
    private Integer missing;
    private Integer available;
    private Integer remaining;
    private Double progress;
    private Long version;
    private String claimedBy;
    private java.time.LocalDateTime claimedTime;
}
