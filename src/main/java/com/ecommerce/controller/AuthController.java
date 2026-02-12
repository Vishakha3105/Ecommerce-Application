package com.ecommerce.controller;

import com.ecommerce.dto.*;
import com.ecommerce.entity.User;
import com.ecommerce.security.JwtUtil;
import com.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            // This will throw exception if authentication fails
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            UserDTO user = userService.getUserByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getId());

            LoginResponse response = new LoginResponse();
            response.setUser(user);
            response.setToken(token);
            response.setMessage("Login successful");
            response.setExpiresIn(86400); // 24 hours

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            LoginResponse response = new LoginResponse();
            response.setMessage("Invalid email or password");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            String email = jwtUtil.extractUsername(token);

            if (jwtUtil.validateToken(token, email)) {
                UserDTO user = userService.getUserByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));

                String newToken = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getId());

                LoginResponse response = new LoginResponse();
                response.setUser(user);
                response.setToken(newToken);
                response.setMessage("Token refreshed successfully");
                response.setExpiresIn(86400);

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // Since JWT is stateless, logout is handled client-side by removing the token
        return ResponseEntity.ok("Logged out successfully");
    }
}
