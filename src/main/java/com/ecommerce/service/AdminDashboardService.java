package com.ecommerce.service;

import com.ecommerce.dto.DashboardStatsDTO;
import com.ecommerce.dto.SalesReportDTO;
import com.ecommerce.dto.TopProductDTO;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();

        // Order statistics
        stats.setTotalOrders(orderRepository.count());
        stats.setPendingOrders(orderRepository.countByStatus(OrderStatus.PENDING));
        stats.setProcessingOrders(orderRepository.countByStatus(OrderStatus.PROCESSING));
        stats.setShippedOrders(orderRepository.countByStatus(OrderStatus.SHIPPED));
        stats.setDeliveredOrders(orderRepository.countByStatus(OrderStatus.DELIVERED));

        // User statistics
        stats.setTotalUsers(userRepository.count());
        stats.setActiveUsers(userRepository.countByIsActiveTrue());
        stats.setNewUsersToday(userRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(1)));

        // Product statistics
        stats.setTotalProducts(productRepository.count());
        stats.setActiveProducts(productRepository.countByIsActiveTrue());
        stats.setLowStockProducts(productRepository.countLowStockProducts());
        stats.setOutOfStockProducts(productRepository.countOutOfStockProducts());

        // Revenue statistics
        stats.setTotalRevenue(orderRepository.getTotalRevenue());
        stats.setTodayRevenue(orderRepository.getRevenueByDateRange(
                LocalDateTime.now().minusDays(1), LocalDateTime.now()));
        stats.setMonthRevenue(orderRepository.getRevenueByDateRange(
                LocalDateTime.now().minusDays(30), LocalDateTime.now()));

        return stats;
    }

    public SalesReportDTO getSalesReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        SalesReportDTO report = new SalesReportDTO();
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        // Sales metrics
        report.setTotalOrders(orderRepository.countByCreatedAtBetween(start, end));
        report.setTotalRevenue(orderRepository.getRevenueByDateRange(start, end));
        report.setAverageOrderValue(orderRepository.getAverageOrderValue(start, end));

        // Order status breakdown
        report.setCompletedOrders(orderRepository.countByStatusAndCreatedAtBetween(
                OrderStatus.DELIVERED, start, end));
        report.setCancelledOrders(orderRepository.countByStatusAndCreatedAtBetween(
                OrderStatus.CANCELLED, start, end));

        // Top products
        report.setTopProducts(orderRepository.getTopSellingProducts(start, end,
                PageRequest.of(0, 10)));

        // Daily sales data for charts
        report.setDailySales(orderRepository.getDailySalesData(start, end));

        return report;
    }

    public List<TopProductDTO> getTopSellingProducts(int limit) {
        return orderRepository.getTopSellingProducts(
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                PageRequest.of(0, limit)
        );
    }

    public List<TopProductDTO> getInStockProducts() {
        return productRepository.findInStockProducts().stream()
                .map(product -> new TopProductDTO(
                        product.getId(),
                        product.getName(),
                        product.getStockQuantity(),
                        product.getLowStockThreshold(),
                        BigDecimal.ZERO // No sales data needed for this view
                ))
                .collect(Collectors.toList());
    }
}
