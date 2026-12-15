package com.skillswap.backend.controller;

import com.skillswap.backend.dto.AdminUserDTO;
import com.skillswap.backend.repository.UserRepository;
import com.skillswap.backend.repository.SkillRequestRepository;
import com.skillswap.backend.repository.MessageRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(
        origins = "http://127.0.0.1:5500",
        allowCredentials = "true"
)
public class AdminController {

    private final UserRepository userRepository;
    private final SkillRequestRepository skillRequestRepository;
    private final MessageRepository messageRepository;

    public AdminController(
            UserRepository userRepository,
            SkillRequestRepository skillRequestRepository,
            MessageRepository messageRepository) {

        this.userRepository = userRepository;
        this.skillRequestRepository = skillRequestRepository;
        this.messageRepository = messageRepository;
    }

    private boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Admin login required"));
        }

        return ResponseEntity.ok(Map.of(
                "totalUsers", userRepository.countTotalUsers(),
                "onlineUsers", userRepository.countOnlineUsers(),
                "totalConnections", skillRequestRepository.countAcceptedRequests(),
                "pendingRequests", skillRequestRepository.countPendingRequests(),
                "rejectedRequests", skillRequestRepository.countRejectedRequests(),
                "totalMessages", messageRepository.countTotalMessages()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Admin login required"));
        }

        List<AdminUserDTO> users = userRepository.findAll()
                .stream()
                .map(user -> new AdminUserDTO(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getAboutMe(),
                        user.getTeachSkills(),
                        user.getLearnSkills(),
                        user.getExperienceLevel(),
                        user.isOnline()
                ))
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/search")
    public ResponseEntity<?> searchUsers(
            @RequestParam String keyword,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Admin login required"));
        }

        String search = keyword.toLowerCase();

        List<AdminUserDTO> users = userRepository.findAll()
                .stream()
                .filter(user ->
                        (user.getName() != null &&
                                user.getName().toLowerCase().contains(search))
                                ||
                                (user.getEmail() != null &&
                                        user.getEmail().toLowerCase().contains(search))
                )
                .map(user -> new AdminUserDTO(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getAboutMe(),
                        user.getTeachSkills(),
                        user.getLearnSkills(),
                        user.getExperienceLevel(),
                        user.isOnline()
                ))
                .toList();

        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Admin login required"));
        }

        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "User not found"));
        }

        // Delete user's requests
        skillRequestRepository.deleteRequestsByUserId(id);

        // Delete user's messages
        messageRepository.deleteMessagesByUserId(id);

        // Delete user
        userRepository.deleteById(id);

        return ResponseEntity.ok(
                Map.of("message", "User and related data deleted successfully")
        );
    }
}