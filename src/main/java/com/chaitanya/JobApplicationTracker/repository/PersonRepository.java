package com.chaitanya.JobApplicationTracker.repository;

import com.chaitanya.JobApplicationTracker.models.Person;
import com.chaitanya.JobApplicationTracker.models.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, Long> {

    Optional<Person> findByUser(Users user);

    Optional<Person> findByUuid(UUID uuid);
}
