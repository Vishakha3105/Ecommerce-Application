package com.ecommerce.service;

import com.ecommerce.entity.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.logging.Logger;

@Service
public class EmailService {

    private static final Logger logger = Logger.getLogger(EmailService.class.getName());

    @Async
    public void sendOrderConfirmationEmail(Order order) {
        // In production, integrate with email service like SendGrid, AWS SES, etc.
        try {
            String emailContent = buildOrderConfirmationEmail(order);

            // Simulate sending email
            logger.info("Sending order confirmation email to: " + order.getUser().getEmail());
            logger.info("Email content: " + emailContent);

            // Simulate delay
            Thread.sleep(1000);

            logger.info("Order confirmation email sent successfully");

        } catch (Exception e) {
            logger.severe("Failed to send order confirmation email: " + e.getMessage());
        }
    }

    @Async
    public void sendShippingNotificationEmail(Order order) {
        try {
            String emailContent = buildShippingNotificationEmail(order);

            logger.info("Sending shipping notification to: " + order.getUser().getEmail());
            logger.info("Tracking number: " + order.getTrackingNumber());
            logger.info("Email content: " + emailContent);

            Thread.sleep(1000);
            logger.info("Shipping notification sent successfully");

        } catch (Exception e) {
            logger.severe("Failed to send shipping notification: " + e.getMessage());
        }
    }

    @Async
    public void sendDeliveryNotificationEmail(Order order) {
        try {
            String emailContent = buildDeliveryNotificationEmail(order);

            logger.info("Sending delivery notification to: " + order.getUser().getEmail());
            logger.info("Email content: " + emailContent);

            Thread.sleep(1000);
            logger.info("Delivery notification sent successfully");

        } catch (Exception e) {
            logger.severe("Failed to send delivery notification: " + e.getMessage());
        }
    }

    @Async
    public void sendCancellationNotificationEmail(Order order) {
        try {
            String emailContent = buildCancellationNotificationEmail(order);

            logger.info("Sending cancellation notification to: " + order.getUser().getEmail());
            logger.info("Email content: " + emailContent);

            Thread.sleep(1000);
            logger.info("Cancellation notification sent successfully");

        } catch (Exception e) {
            logger.severe("Failed to send cancellation notification: " + e.getMessage());
        }
    }

    private String buildOrderConfirmationEmail(Order order) {
        return String.format(
                "Dear %s,\n\n" +
                        "Thank you for your order!\n\n" +
                        "Order Number: %s\n" +
                        "Order Total: $%.2f\n" +
                        "Status: %s\n\n" +
                        "We'll send you updates as your order is processed.\n\n" +
                        "Best regards,\n" +
                        "Your E-commerce Team",
                order.getUser().getFullName(),
                order.getOrderNumber(),
                order.getTotalAmount(),
                order.getStatus()
        );
    }

    private String buildShippingNotificationEmail(Order order) {
        return String.format(
                "Dear %s,\n\n" +
                        "Good news! Your order has been shipped.\n\n" +
                        "Order Number: %s\n" +
                        "Tracking Number: %s\n" +
                        "Shipped Date: %s\n\n" +
                        "You can track your package using the tracking number above.\n\n" +
                        "Best regards,\n" +
                        "Your E-commerce Team",
                order.getUser().getFullName(),
                order.getOrderNumber(),
                order.getTrackingNumber(),
                order.getShippedAt()
        );
    }

    private String buildDeliveryNotificationEmail(Order order) {
        return String.format(
                "Dear %s,\n\n" +
                        "Your order has been delivered!\n\n" +
                        "Order Number: %s\n" +
                        "Delivered Date: %s\n\n" +
                        "We hope you love your purchase. Please consider leaving a review!\n\n" +
                        "Best regards,\n" +
                        "Your E-commerce Team",
                order.getUser().getFullName(),
                order.getOrderNumber(),
                order.getDeliveredAt()
        );
    }

    private String buildCancellationNotificationEmail(Order order) {
        return String.format(
                "Dear %s,\n\n" +
                        "Your order has been cancelled as requested.\n\n" +
                        "Order Number: %s\n" +
                        "Cancellation Date: %s\n\n" +
                        "If you paid for this order, a refund will be processed within 3-5 business days.\n\n" +
                        "Best regards,\n" +
                        "Your E-commerce Team",
                order.getUser().getFullName(),
                order.getOrderNumber(),
                order.getUpdatedAt()
        );
    }
}
