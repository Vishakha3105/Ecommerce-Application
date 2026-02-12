package com.ecommerce.repository;

import com.ecommerce.entity.User;
import com.ecommerce.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // Add these missing methods:
    long countByIsActiveTrue();
    long countByCreatedAtAfter(LocalDateTime date);

    List<User> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);

    @Query("SELECT u FROM User u WHERE u.id NOT IN " +
            "(SELECT DISTINCT o.user.id FROM Order o WHERE o.createdAt > :date)")
    List<User> findInactiveUsers(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.user.id = :userId")
    Long getUserOrderCount(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.user.id = :userId AND o.status = 'DELIVERED'")
    BigDecimal getUserTotalSpent(@Param("userId") Long userId);

    @Query("SELECT u FROM User u WHERE " +
            "(:keyword IS NULL OR u.firstName LIKE %:keyword% OR u.lastName LIKE %:keyword% OR u.email LIKE %:keyword%) " +
            "AND (:role IS NULL OR u.role = :role) " +
            "AND (:isActive IS NULL OR u.isActive = :isActive) " +
            "AND (:startDate IS NULL OR u.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR u.createdAt <= :endDate)")
    Page<User> findUsersWithFilters(@Param("keyword") String keyword,
                                    @Param("role") Role role,
                                    @Param("isActive") Boolean isActive,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate,
                                    Pageable pageable);
}