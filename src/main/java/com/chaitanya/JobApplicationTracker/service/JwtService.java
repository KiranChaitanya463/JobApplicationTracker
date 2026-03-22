package com.chaitanya.JobApplicationTracker.service;

import com.chaitanya.JobApplicationTracker.models.Person;
import com.chaitanya.JobApplicationTracker.models.Users;
import com.chaitanya.JobApplicationTracker.repository.PersonRepository;
import com.chaitanya.JobApplicationTracker.repository.UsersRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private final UsersRepository usersRepository;
    private final PersonRepository personRepository;

    public JwtService(UsersRepository usersRepository, PersonRepository personRepository) {
        this.usersRepository = usersRepository;
        this.personRepository = personRepository;
    }

    public String generateToken(String email) {
        return Jwts
                .builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, String email) {
        String extractedEmail = extractEmail(token);
        return extractedEmail.equals(email) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public UUID extractPersonUuid(String token) {
        String email = extractEmail(token);
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Person person = personRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Person not found"));
        return person.getUuid();
    }
}