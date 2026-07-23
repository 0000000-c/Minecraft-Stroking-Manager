package com.mcstorking.controller;

import com.mcstorking.dto.AuthRequest;
import com.mcstorking.dto.AuthResponse;
import com.mcstorking.dto.ChangePasswordRequest;
import com.mcstorking.dto.RegisterRequest;
import com.mcstorking.dto.UserOnlineStatusDTO;
import com.mcstorking.service.AuthService;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        logger.info("POST /api/auth/register - username: {}", request.getUsername());
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (RuntimeException e) {
            logger.error("Registration failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new AuthResponse(null, null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        logger.info("POST /api/auth/login - username: {}", request.getUsername());
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (RuntimeException e) {
            logger.error("Login failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new AuthResponse(null, null));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = "X-Username", required = false) String username) {
        logger.info("POST /api/auth/change-password - username: {}", username);
        try {
            authService.changePassword(username, request);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            logger.error("Change password failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserOnlineStatusDTO>> getAllUsersWithOnlineStatus() {
        logger.info("GET /api/auth/users");
        return ResponseEntity.ok(authService.getAllUsersWithOnlineStatus());
    }

    @DeleteMapping("/users/{username}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String username,
            @RequestHeader(value = "X-Username", required = false) String currentUsername) {
        logger.info("DELETE /api/auth/users/{} by {}", username, currentUsername);
        try {
            authService.deleteUser(username, currentUsername);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            logger.error("Delete user failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/admin/register")
    public ResponseEntity<AuthResponse> registerAdmin(
            @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Username", required = false) String currentUsername) {
        logger.info("POST /api/auth/admin/register - username: {} by {}", request.getUsername(), currentUsername);
        try {
            return ResponseEntity.ok(authService.registerAdmin(request, currentUsername));
        } catch (RuntimeException e) {
            logger.error("Admin register failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new AuthResponse(null, null));
        }
    }
}