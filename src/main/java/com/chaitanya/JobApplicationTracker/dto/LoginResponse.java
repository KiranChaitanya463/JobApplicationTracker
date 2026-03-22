package com.chaitanya.JobApplicationTracker.dto;

import java.util.UUID;

public class LoginResponse {

    private String token;
    private String username;
    private UUID personUuid;
    private String fullName;

    public LoginResponse() {
    }

    public LoginResponse(String token, String username, UUID personUuid, String fullName) {
        this.token = token;
        this.username = username;
        this.personUuid = personUuid;
        this.fullName = fullName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UUID getPersonUuid() {
        return personUuid;
    }

    public void setPersonUuid(UUID personUuid) {
        this.personUuid = personUuid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}