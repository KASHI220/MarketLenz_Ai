package com.marketlenz.auth.repository;

import com.marketlenz.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUserEmail(String email);

    boolean existsByUserEmail(String email);
}
