
package com.mcstorking.parser;

import com.mcstorking.entity.StockItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MaterialListParser {

    private static final Pattern DATA_LINE_PATTERN = Pattern.compile(
            "\\|\\s*([^|]+?)\\s*\\|\\s*(\\d+)\\s*\\|\\s*(\\d+)\\s*\\|\\s*(\\d+)\\s*\\|"
    );

    private static final String SEPARATOR_LINE_PREFIX = "+---";
    private static final String HEADER_LINE_KEYWORD = "Item";

    public List<StockItem> parse(String textContent) {
        List<StockItem> items = new ArrayList<>();
        
        if (textContent == null || textContent.isEmpty()) {
            return items;
        }

        String[] lines = textContent.split("\\r?\\n");
        
        for (String line : lines) {
            line = line.trim();
            
            if (line.isEmpty()) {
                continue;
            }
            
            if (line.startsWith(SEPARATOR_LINE_PREFIX)) {
                continue;
            }
            
            if (line.contains(HEADER_LINE_KEYWORD) && line.contains("Total")) {
                continue;
            }
            
            if (line.contains("放置原理图")) {
                continue;
            }
            
            Matcher matcher = DATA_LINE_PATTERN.matcher(line);
            if (matcher.find()) {
                String itemName = matcher.group(1).trim();
                int total = Integer.parseInt(matcher.group(2).trim());
                int missing = Integer.parseInt(matcher.group(3).trim());
                int available = Integer.parseInt(matcher.group(4).trim());
                
                StockItem item = new StockItem();
                item.setItemName(itemName);
                item.setTotal(total);
                item.setCollected(available);
                item.setMissing(missing);
                item.setAvailable(available);
                
                items.add(item);
            }
        }
        
        return items;
    }
}
