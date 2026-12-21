package com.skillswap.backend.controller;

import com.skillswap.backend.User;
import com.skillswap.backend.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final Map<String, String> otpStorage = new HashMap<>();
    private final SecureRandom secureRandom = new SecureRandom();

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register User
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {

        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Name, email and password are required!")
            );
        }

        String email = user.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email already registered! Please login.")
            );
        }

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOnline(false);
        user.setLastSeen(null);

        return ResponseEntity.ok(userRepository.save(user));
    }

    // Get All Users
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Login User
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody Map<String, String> credentials) {

        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email and password are required")
            );
        }

        User user = userRepository.findByEmail(email.trim())
                .orElse(null);

        if (user == null || !passwordMatches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Invalid email or password")
            );
        }

        if (!isBCryptPassword(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
        }

        return ResponseEntity.ok(user);
    }

    // Update Profile
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id,
                           @RequestBody User updatedUser) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updatedUser.getName() != null)
            user.setName(updatedUser.getName());

        if (updatedUser.getAboutMe() != null)
            user.setAboutMe(updatedUser.getAboutMe());

        if (updatedUser.getPhoto() != null)
            user.setPhoto(updatedUser.getPhoto());

        if (updatedUser.getTeachSkills() != null)
            user.setTeachSkills(updatedUser.getTeachSkills());

        if (updatedUser.getLearnSkills() != null)
            user.setLearnSkills(updatedUser.getLearnSkills());

        if (updatedUser.getExperienceLevel() != null)
            user.setExperienceLevel(updatedUser.getExperienceLevel());

        return userRepository.save(user);
    }

    // Change Password
    @PutMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> passwords) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String currentPassword = passwords.get("currentPassword");
        String newPassword = passwords.get("newPassword");

        if (currentPassword == null || newPassword == null
                || currentPassword.isBlank() || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Password fields cannot be empty!")
            );
        }

        if (!passwordMatches(currentPassword, user.getPassword())) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Current password is incorrect!")
            );
        }

        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "New password must contain at least 8 characters!")
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully!")
        );
    }

    // Update Chat Presence
    @PutMapping("/{id}/online")
    public ResponseEntity<?> updateOnlineStatus(
            @PathVariable Long id,
            @RequestParam boolean online) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setOnline(online);

        if (!online) {
            user.setLastSeen(LocalDateTime.now());
        }

        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "online", user.isOnline(),
                "lastSeen", user.getLastSeen() == null
                        ? "" : user.getLastSeen().toString()
        ));
    }

    // Get Chat Presence
    @GetMapping("/{id}/presence")
    public ResponseEntity<?> getPresence(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();

        response.put("online", user.isOnline());
        response.put("lastSeen", user.getLastSeen());

        return ResponseEntity.ok(response);
    }

    // Generate OTP
    @PostMapping("/forgot-password")
    public String generateOTP(@RequestBody Map<String, String> data) {

        String email = data.get("email");

        if (email == null || email.isBlank()) {
            return "Please enter your email!";
        }

        User user = userRepository.findByEmail(email.trim())
                .orElse(null);

        if (user == null) {
            return "If the email is registered, an OTP will be generated.";
        }

        String otp = String.format("%06d",
                secureRandom.nextInt(1000000));

        otpStorage.put(email.trim().toLowerCase(), otp);

        System.out.println("Forgot Password OTP for "
                + email + " : " + otp);

        return "OTP generated successfully! Check IntelliJ console.";
    }

    // Verify OTP and Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> data) {

        String email = data.get("email");
        String otp = data.get("otp");
        String newPassword = data.get("newPassword");

        if (email == null || otp == null || newPassword == null
                || email.isBlank() || otp.isBlank() || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "All fields are required!")
            );
        }

        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Password must contain at least 8 characters!")
            );
        }

        String emailKey = email.trim().toLowerCase();
        String storedOTP = otpStorage.get(emailKey);

        if (storedOTP == null || !storedOTP.equals(otp)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid OTP!")
            );
        }

        User user = userRepository.findByEmail(emailKey)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "User not found!")
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        otpStorage.remove(emailKey);

        return ResponseEntity.ok(
                Map.of("message", "Password reset successfully!")
        );
    }

    // Delete User
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);

        return "User deleted successfully!";
    }

    // Check Password
    private boolean passwordMatches(String rawPassword,
                                    String storedPassword) {

        if (rawPassword == null || storedPassword == null) {
            return false;
        }

        if (isBCryptPassword(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        return rawPassword.equals(storedPassword);
    }

    // Identify BCrypt Hash
    private boolean isBCryptPassword(String password) {

        return password != null &&
                (password.startsWith("$2a$") ||
                        password.startsWith("$2b$") ||
                        password.startsWith("$2y$"));
    }
}
