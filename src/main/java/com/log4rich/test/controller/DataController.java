package com.log4rich.test.controller;

import com.log4rich.test.model.User;
import com.log4rich.test.service.UserService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Data controller to test JPA/Hibernate logging through log4Rich.
 * Exercises database operations that generate SQL logging.
 */
@RestController
@RequestMapping("/api/data")
public class DataController {

    private static final Logger logger = LogManager.getLogger(DataController.class);

    private final UserService userService;

    public DataController(UserService userService) {
        this.userService = userService;
        logger.info("DataController initialized with UserService");
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "getAllUsers");

        try {
            logger.info("Fetching all users");
            List<User> users = userService.findAllUsers();
            logger.info("Returning {} users", users.size());
            return ResponseEntity.ok(users);
        } finally {
            ThreadContext.clearAll();
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "getUserById");
        ThreadContext.put("userId", String.valueOf(id));

        try {
            logger.info("Fetching user by id: {}", id);

            return userService.findById(id)
                    .map(user -> {
                        logger.info("Found user: {}", user.getUsername());
                        return ResponseEntity.ok(user);
                    })
                    .orElseGet(() -> {
                        logger.warn("User not found: id={}", id);
                        return ResponseEntity.notFound().build();
                    });
        } finally {
            ThreadContext.clearAll();
        }
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> request) {
        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "createUser");

        try {
            String username = request.get("username");
            String email = request.get("email");

            logger.info("Creating user: username={}, email={}", username, email);

            if (username == null || email == null) {
                logger.warn("Invalid request: missing username or email");
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "username and email are required"));
            }

            User user = userService.createUser(username, email);
            logger.info("Created user successfully: id={}", user.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(user);

        } catch (IllegalArgumentException e) {
            logger.error("Failed to create user: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } finally {
            ThreadContext.clearAll();
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "deleteUser");
        ThreadContext.put("userId", String.valueOf(id));

        try {
            logger.info("Deleting user: id={}", id);
            userService.deleteUser(id);
            logger.info("User deleted successfully: id={}", id);

            return ResponseEntity.ok(Map.of("message", "User deleted", "id", id));
        } finally {
            ThreadContext.clearAll();
        }
    }

    @GetMapping("/users/active")
    public ResponseEntity<List<User>> getActiveUsers() {
        ThreadContext.put("operation", "getActiveUsers");

        try {
            logger.info("Fetching active users");
            List<User> users = userService.findActiveUsers();
            logger.info("Found {} active users", users.size());
            return ResponseEntity.ok(users);
        } finally {
            ThreadContext.clearAll();
        }
    }

    @GetMapping("/users/search")
    public ResponseEntity<?> searchUsers(
            @RequestParam String pattern,
            @RequestParam(defaultValue = "false") boolean async) {

        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "searchUsers");
        ThreadContext.put("pattern", pattern);
        ThreadContext.put("async", String.valueOf(async));

        try {
            logger.info("Searching users with pattern: {}, async: {}", pattern, async);

            if (async) {
                CompletableFuture<List<User>> future = userService.searchUsersAsync(pattern);
                List<User> users = future.join(); // Wait for result
                logger.info("Async search completed, found {} users", users.size());
                return ResponseEntity.ok(users);
            } else {
                // Sync search would go here, but we'll just use findAll for now
                List<User> users = userService.findAllUsers();
                logger.info("Sync search completed, found {} users", users.size());
                return ResponseEntity.ok(users);
            }
        } finally {
            ThreadContext.clearAll();
        }
    }

    @PostMapping("/users/generate")
    public ResponseEntity<?> generateTestData(@RequestParam(defaultValue = "10") int count) {
        String requestId = UUID.randomUUID().toString();
        ThreadContext.put("requestId", requestId);
        ThreadContext.put("operation", "generateTestData");
        ThreadContext.put("count", String.valueOf(count));

        try {
            logger.info("Generating {} test users", count);

            if (count < 1 || count > 100) {
                logger.warn("Invalid count: {}. Must be between 1 and 100", count);
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "count must be between 1 and 100"));
            }

            userService.generateTestData(count);
            logger.info("Test data generation completed: {} users", count);

            return ResponseEntity.ok(Map.of(
                    "message", "Test data generated",
                    "count", count
            ));
        } finally {
            ThreadContext.clearAll();
        }
    }

    @PutMapping("/users/{id}/login")
    public ResponseEntity<?> updateLastLogin(@PathVariable Long id) {
        ThreadContext.put("operation", "updateLastLogin");
        ThreadContext.put("userId", String.valueOf(id));

        try {
            logger.info("Updating last login for user: {}", id);

            return userService.updateLastLogin(id)
                    .map(user -> {
                        logger.info("Updated last login for: {}", user.getUsername());
                        return ResponseEntity.ok(user);
                    })
                    .orElseGet(() -> {
                        logger.warn("User not found for login update: id={}", id);
                        return ResponseEntity.notFound().build();
                    });
        } finally {
            ThreadContext.clearAll();
        }
    }
}
