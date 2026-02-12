package com.ecommerce.controller;

import com.ecommerce.dto.UserDTO;
import com.ecommerce.dto.UpdateProfileRequest;
import com.ecommerce.dto.ChangePasswordRequest;
import com.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "*")
public class UserProfileController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<UserDTO> getProfile(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userService.getUserById(userId)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<UserDTO> updateProfile(@RequestBody UpdateProfileRequest request,
                                                 HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            UserDTO updatedUser = userService.updateProfile(userId, request);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request,
                                                 HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            userService.changePassword(userId, request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok("Password changed successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/deactivate")
    public ResponseEntity<String> deactivateAccount(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userService.deactivateAccount(userId)) {
            return ResponseEntity.ok("Account deactivated successfully");
        }
        return ResponseEntity.badRequest().body("Failed to deactivate account");
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return userId;
    }
}
