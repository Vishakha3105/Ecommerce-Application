// Enhanced LoginResponse DTO
package com.ecommerce.dto;

public class LoginResponse {
    private UserDTO user;
    private String token;
    private String message;
    private long expiresIn;

    public LoginResponse() {}

    // Getters and setters
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }
}