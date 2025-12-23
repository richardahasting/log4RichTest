package com.log4rich.test.repository;

import com.log4rich.test.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository to test Hibernate SQL logging through log4Rich.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findByActiveTrue();

    @Query("SELECT u FROM User u WHERE u.username LIKE %:pattern%")
    List<User> searchByUsernamePattern(String pattern);

    @Query(value = "SELECT * FROM users WHERE active = true ORDER BY created_at DESC", nativeQuery = true)
    List<User> findActiveUsersNative();

    long countByActive(boolean active);
}
