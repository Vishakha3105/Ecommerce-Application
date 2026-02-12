package com.ecommerce.service;

import com.ecommerce.dto.AdminUserDTO;
import com.ecommerce.dto.UserSearchRequest;
import com.ecommerce.entity.Role;
import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminUserService {

    @Autowired
    private UserRepository userRepository;

    public Page<AdminUserDTO> searchUsers(UserSearchRequest request, Pageable pageable) {
        // Convert string role to Role enum
        Role roleEnum = null;
        if (request.getRole() != null && !request.getRole().isEmpty()) {
            try {
                roleEnum = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid role provided, use null to ignore role filter
                roleEnum = null;
            }
        }

        return userRepository.findUsersWithFilters(
                request.getKeyword(),
                roleEnum,  // Use the converted enum instead of string
                request.getIsActive(),
                request.getStartDate(),
                request.getEndDate(),
                pageable
        ).map(this::convertToAdminDTO);
    }

    public List<AdminUserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToAdminDTO)
                .collect(Collectors.toList());
    }

    public Optional<AdminUserDTO> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToAdminDTO);
    }

    public AdminUserDTO updateUserStatus(Long userId, boolean isActive) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setIsActive(isActive);
        User savedUser = userRepository.save(user);
        return convertToAdminDTO(savedUser);
    }

    public AdminUserDTO updateUserRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(newRole);
        User savedUser = userRepository.save(user);
        return convertToAdminDTO(savedUser);
    }

    public boolean deleteUser(Long userId) {
        if (userRepository.existsById(userId)) {
            // Soft delete by deactivating instead of hard delete
            return updateUserStatus(userId, false) != null;
        }
        return false;
    }

    public List<AdminUserDTO> getNewUsers(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return userRepository.findByCreatedAtAfterOrderByCreatedAtDesc(since)
                .stream()
                .map(this::convertToAdminDTO)
                .collect(Collectors.toList());
    }

    public List<AdminUserDTO> getInactiveUsers(int days) {
        // Users who haven't placed an order in X days
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return userRepository.findInactiveUsers(since)
                .stream()
                .map(this::convertToAdminDTO)
                .collect(Collectors.toList());
    }

    private AdminUserDTO convertToAdminDTO(User user) {
        return new AdminUserDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name(),
                user.getIsActive(),
                user.getCreatedAt(),
                getUserOrderCount(user.getId()),
                getUserTotalSpent(user.getId())
        );
    }



    private Long getUserOrderCount(Long userId) {
        return userRepository.getUserOrderCount(userId);
    }

    private BigDecimal getUserTotalSpent(Long userId) {
        return userRepository.getUserTotalSpent(userId);
    }
}

