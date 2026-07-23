
package com.mcstorking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockListDTO {

    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private List<StockItemDTO> items;
}
