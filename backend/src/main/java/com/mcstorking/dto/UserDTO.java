package com.mcstorking.dto;

import com.mcstorking.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private Boolean firstLogin;
    private LocalDateTime createdAt;

    public static UserDTO fromEntity(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getFirstLogin(),
                user.getCreatedAt()
        );
    }
    
    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }
}