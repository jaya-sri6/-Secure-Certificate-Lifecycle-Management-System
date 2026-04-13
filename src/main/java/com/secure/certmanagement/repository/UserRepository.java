package com.secure.certmanagement.repository;

import com.secure.certmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity providing database operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by username.
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if user with given username exists.
     */
    boolean existsByUsername(String username);

    /**
     * Check if user with given email exists.
     */
    boolean existsByEmail(String email);

    /**
     * Find user by email.
     */
    Optional<User> findByEmail(String email);
}
