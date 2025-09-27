package com.exemple.taskmanager.repository;

import com.exemple.taskmanager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByUsernameContainingIgnoreCase(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
}