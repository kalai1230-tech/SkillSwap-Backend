package com.skillswap.backend.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(
        origins = {"http://127.0.0.1:5500", "http://localhost:5500"},
        allowCredentials = "true"
)
public class AdminAuthController {

    @Value("${skillswap.admin.email}")
    private String adminEmail;

    @Value("${skillswap.admin.password}")
    private String adminPassword;

    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(
            @RequestBody Map<String, String> credentials,
            HttpSession session) {

        String email = credentials.get("email");
        String password = credentials.get("password");

        if (adminEmail.equals(email) &&
                adminPassword.equals(password)) {

            session.setAttribute("isAdmin", true);

            return ResponseEntity.ok(
                    Map.of("message", "Admin login successful")
            );
        }

        return ResponseEntity.status(401).body(
                Map.of("message", "Invalid admin email or password")
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> adminLogout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Admin logged out successfully")
        );
    }
}