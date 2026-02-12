package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.User;
import com.ecommerce.dto.TopProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Existing methods
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    Page<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);
    Optional<Order> findByIdAndUserId(Long orderId, Long userId);
    Optional<Order> findByOrderNumber(String orderNumber);

    // Add these missing methods:
    Long countByStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :start AND :end")
    BigDecimal getRevenueByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(AVG(o.totalAmount), 0) FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :start AND :end")
    BigDecimal getAverageOrderValue(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    Long countByStatusAndCreatedAtBetween(OrderStatus status, LocalDateTime start, LocalDateTime end);

    @Query("SELECT new com.ecommerce.dto.TopProductDTO(p.id, p.name, CAST(SUM(oi.quantity) as INTEGER), p.stockQuantity, SUM(oi.price * oi.quantity)) " +
            "FROM OrderItem oi JOIN oi.product p JOIN oi.order o " +
            "WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :start AND :end " +
            "GROUP BY p.id, p.name, p.stockQuantity " +
            "ORDER BY SUM(oi.quantity) DESC")
    List<TopProductDTO> getTopSellingProducts(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end,
                                              Pageable pageable);

    @Query("SELECT function('date', o.createdAt), SUM(o.totalAmount) " +
            "FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :start AND :end " +
            "GROUP BY function('date', o.createdAt) ORDER BY function('date', o.createdAt)")
    List<Object[]> getDailySalesDataRaw(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Helper method - implement in service instead of repository
    default Map<LocalDate, BigDecimal> getDailySalesData(LocalDateTime start, LocalDateTime end) {
        // This will need to be implemented in the service layer
        return null;
    }

    @Query("SELECT o FROM Order o JOIN o.orderItems oi JOIN oi.product p " +
            "WHERE p.stockQuantity <= p.lowStockThreshold AND p.trackInventory = true")
    List<Order> findOrdersWithLowInventoryItems();
}