package com.ecommerce.controller;

import com.ecommerce.dto.*;
import com.ecommerce.entity.Role;
import com.ecommerce.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    @PostMapping("/search")
    public ResponseEntity<Page<AdminUserDTO>> searchUsers(
            @RequestBody UserSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<AdminUserDTO> users = adminUserService.searchUsers(request, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping
    public ResponseEntity<List<AdminUserDTO>> getAllUsers() {
        List<AdminUserDTO> users = adminUserService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<AdminUserDTO> getUserById(@PathVariable Long userId) {
        return adminUserService.getUserById(userId)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{userId}/status")
    public ResponseEntity<AdminUserDTO> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean isActive) {

        try {
            AdminUserDTO user = adminUserService.updateUserStatus(userId, isActive);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{userId}/role")
    public ResponseEntity<AdminUserDTO> updateUserRole(
            @PathVariable Long userId,
            @RequestParam String role) {

        try {
            Role newRole = Role.valueOf(role.toUpperCase());
            AdminUserDTO user = adminUserService.updateUserRole(userId, newRole);
            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Long userId) {
        if (adminUserService.deleteUser(userId)) {
            return ResponseEntity.ok("User deactivated successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/new")
    public ResponseEntity<List<AdminUserDTO>> getNewUsers(
            @RequestParam(defaultValue = "7") int days) {

        List<AdminUserDTO> users = adminUserService.getNewUsers(days);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<AdminUserDTO>> getInactiveUsers(
            @RequestParam(defaultValue = "30") int days) {

        List<AdminUserDTO> users = adminUserService.getInactiveUsers(days);
        return ResponseEntity.ok(users);
    }
}
