package com.log4rich.test.service;

import com.log4rich.test.model.User;
import com.log4rich.test.repository.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * User service demonstrating:
 * - Transaction logging
 * - Cache operations logging
 * - Async method logging
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        logger.info("UserService initialized with repository: {}", userRepository.getClass().getSimpleName());
    }

    @Cacheable(value = "users", key = "#id")
    public Optional<User> findById(Long id) {
        logger.info("Finding user by id: {} (cache miss - hitting database)", id);
        ThreadContext.put("operation", "findById");
        ThreadContext.put("userId", String.valueOf(id));

        try {
            Optional<User> user = userRepository.findById(id);
            if (user.isPresent()) {
                logger.debug("Found user: {}", user.get());
            } else {
                logger.warn("User not found with id: {}", id);
            }
            return user;
        } finally {
            ThreadContext.remove("operation");
            ThreadContext.remove("userId");
        }
    }

    @Cacheable(value = "users", key = "#username")
    public Optional<User> findByUsername(String username) {
        logger.info("Finding user by username: {} (cache miss)", username);
        return userRepository.findByUsername(username);
    }

    public List<User> findAllUsers() {
        logger.info("Fetching all users from database");
        List<User> users = userRepository.findAll();
        logger.info("Found {} users", users.size());
        return users;
    }

    public List<User> findActiveUsers() {
        logger.info("Fetching active users");
        return userRepository.findByActiveTrue();
    }

    @CacheEvict(value = "users", allEntries = true)
    public User createUser(String username, String email) {
        logger.info("Creating new user: username={}, email={}", username, email);

        // Check for existing user
        if (userRepository.findByUsername(username).isPresent()) {
            logger.error("Username already exists: {}", username);
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        if (userRepository.findByEmail(email).isPresent()) {
            logger.error("Email already exists: {}", email);
            throw new IllegalArgumentException("Email already exists: " + email);
        }

        User user = new User(username, email);
        User saved = userRepository.save(user);
        logger.info("Created user successfully: {}", saved);
        return saved;
    }

    @CacheEvict(value = "users", key = "#id")
    public Optional<User> updateLastLogin(Long id) {
        logger.info("Updating last login for user: {}", id);
        return userRepository.findById(id)
                .map(user -> {
                    user.setLastLogin(LocalDateTime.now());
                    User updated = userRepository.save(user);
                    logger.info("Updated last login for user: {}", updated);
                    return updated;
                });
    }

    @CacheEvict(value = "users", allEntries = true)
    public void deleteUser(Long id) {
        logger.info("Deleting user with id: {}", id);
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            logger.info("User deleted successfully: id={}", id);
        } else {
            logger.warn("Attempted to delete non-existent user: id={}", id);
        }
    }

    /**
     * Async method to demonstrate logging in async context.
     */
    @Async
    public CompletableFuture<List<User>> searchUsersAsync(String pattern) {
        String threadName = Thread.currentThread().getName();
        logger.info("Async search started on thread: {} for pattern: {}", threadName, pattern);

        ThreadContext.put("asyncOperation", "searchUsers");
        ThreadContext.put("searchPattern", pattern);

        try {
            // Simulate some processing time
            Thread.sleep(100);

            List<User> results = userRepository.searchByUsernamePattern(pattern);
            logger.info("Async search completed on thread: {}, found {} results",
                    threadName, results.size());

            return CompletableFuture.completedFuture(results);
        } catch (InterruptedException e) {
            logger.error("Async search interrupted", e);
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        } finally {
            ThreadContext.remove("asyncOperation");
            ThreadContext.remove("searchPattern");
        }
    }

    /**
     * Method to generate test data and exercise database logging.
     */
    public void generateTestData(int count) {
        logger.info("Generating {} test users", count);

        for (int i = 0; i < count; i++) {
            String username = "testuser" + System.currentTimeMillis() + "_" + i;
            String email = username + "@test.com";

            try {
                User user = new User(username, email);
                userRepository.save(user);
                logger.debug("Created test user: {}", username);
            } catch (Exception e) {
                logger.error("Failed to create test user: {}", username, e);
            }
        }

        logger.info("Test data generation completed: {} users created", count);
    }
}
