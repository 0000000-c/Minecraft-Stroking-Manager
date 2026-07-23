
package com.mcstorking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockItemUpdateMessage {
    private Long stockListId;
    private StockItemDTO item;
}
