package com.mcstorking.service;

import com.mcstorking.config.JwtUtil;
import com.mcstorking.config.SimpleWebSocketHandler;
import com.mcstorking.dto.AuthRequest;
import com.mcstorking.dto.AuthResponse;
import com.mcstorking.dto.ChangePasswordRequest;
import com.mcstorking.dto.RegisterRequest;
import com.mcstorking.dto.UserDTO;
import com.mcstorking.dto.UserOnlineStatusDTO;
import com.mcstorking.entity.User;
import com.mcstorking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    public void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            admin.setFirstLogin(true);
            userRepository.save(admin);
            logger.info("Admin user created: admin");
        }
    }

    public AuthResponse register(RegisterRequest request) {
        logger.info("Registering user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("邮箱已被注册");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole("ROLE_USER");
        user.setFirstLogin(true);

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername());
        
        logger.info("User registered successfully: {}", request.getUsername());
        return new AuthResponse(token, UserDTO.fromEntity(user));
    }

    public AuthResponse login(AuthRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        UserDTO userDTO = UserDTO.fromEntity(user);
        
        if (user.getFirstLogin()) {
            user.setFirstLogin(false);
            userRepository.save(user);
        }

        String token = jwtUtil.generateToken(user.getUsername());
        
        logger.info("User logged in successfully: {}", request.getUsername());
        return new AuthResponse(token, userDTO);
    }

    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return UserDTO.fromEntity(user);
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        logger.info("Changing password for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }

        if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setFirstLogin(false);
        userRepository.save(user);

        logger.info("Password changed successfully for user: {}", username);
    }

    public List<UserOnlineStatusDTO> getAllUsersWithOnlineStatus() {
        List<User> allUsers = userRepository.findAll();
        Map<String, String> onlineUsers = SimpleWebSocketHandler.getOnlineUsers();
        
        return allUsers.stream()
                .map(user -> new UserOnlineStatusDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getRole(),
                        onlineUsers.containsValue(user.getUsername())
                ))
                .collect(Collectors.toList());
    }

    public void deleteUser(String username, String currentUsername) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if ("ROLE_ADMIN".equals(user.getRole()) && !username.equals(currentUsername)) {
            throw new RuntimeException("不能删除其他管理员");
        }

        if (username.equals(currentUsername)) {
            throw new RuntimeException("不能删除自己");
        }

        userRepository.delete(user);
        logger.info("User deleted: {} by {}", username, currentUsername);
    }

    public AuthResponse registerAdmin(RegisterRequest request, String currentUsername) {
        logger.info("Admin registering user: {} by {}", request.getUsername(), currentUsername);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("邮箱已被注册");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(request.getRole() != null ? request.getRole() : "ROLE_USER");
        user.setFirstLogin(true);

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername());
        
        logger.info("User registered by admin: {}", request.getUsername());
        return new AuthResponse(token, UserDTO.fromEntity(user));
    }
}