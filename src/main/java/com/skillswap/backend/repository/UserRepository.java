package com.skillswap.backend.repository;

import com.skillswap.backend.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user using email
    Optional<User> findByEmail(String email);

    // Check whether email already exists
    boolean existsByEmailIgnoreCase(String email);

    // Total registered users
    @Query("SELECT COUNT(u) FROM User u")
    long countTotalUsers();

    // Total online users
    @Query("SELECT COUNT(u) FROM User u WHERE u.online = true")
    long countOnlineUsers();

    // Count online users
    long countByOnlineTrue();

}
