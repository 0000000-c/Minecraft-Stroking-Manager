package com.mcstorking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserOnlineStatusDTO {
    private Long id;
    private String username;
    private String role;
    private boolean online;
    
    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }
}