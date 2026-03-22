package com.chaitanya.JobApplicationTracker.service;

import com.chaitanya.JobApplicationTracker.dto.LoginRequest;
import com.chaitanya.JobApplicationTracker.dto.LoginResponse;
import com.chaitanya.JobApplicationTracker.dto.RegisterRequest;
import com.chaitanya.JobApplicationTracker.models.Person;
import com.chaitanya.JobApplicationTracker.models.Users;
import com.chaitanya.JobApplicationTracker.repository.PersonRepository;
import com.chaitanya.JobApplicationTracker.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthenticationService {

    private final UsersRepository usersRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationService(UsersRepository usersRepository, PersonRepository personRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.personRepository = personRepository;
    }

    public String register(RegisterRequest request) {

        if (usersRepository.findByEmail(request.getEmail()).isPresent()) {
            return "Email already exists";
        }

        if (usersRepository.findByUsername(request.getUsername()).isPresent()) {
            return "Username already exists";
        }

        Users user = new Users();
        user.setUuid(UUID.randomUUID());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user = usersRepository.save(user);

        Person person = new Person();

        person.setFullName(request.getUsername());
        person.setCreatedAt(LocalDateTime.now());
        person.setUpdatedAt(LocalDateTime.now());
        person.setUuid(UUID.randomUUID());
        person.setUser(user);

        personRepository.save(person);

        return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request) {

        Users user = usersRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        Person person = personRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Person not found for this user"));

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(token, user.getUsername(), person.getUuid(), person.getFullName());
    }
}