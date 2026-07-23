
package com.mcstorking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportRequest {
    private Long stockListId;
    private String textContent;
}
