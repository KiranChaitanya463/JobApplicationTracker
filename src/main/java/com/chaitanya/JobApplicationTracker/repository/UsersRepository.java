package com.chaitanya.JobApplicationTracker.repository;

import com.chaitanya.JobApplicationTracker.models.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsersRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String email);

    Optional<Users> findByUsername(String username);

    Optional<Users> findByUuid(UUID uuid);
}