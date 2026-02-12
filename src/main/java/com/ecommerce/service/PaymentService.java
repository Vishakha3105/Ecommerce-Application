package com.ecommerce.service;

import com.ecommerce.dto.PaymentDetailsDTO;
import com.ecommerce.dto.PaymentResult;
import com.ecommerce.entity.*;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Value("${payment.stripe.secret-key:sk_test_dummy}")
    private String stripeSecretKey;

    @Value("${payment.paypal.client-id:dummy}")
    private String paypalClientId;

    public PaymentResult processPayment(BigDecimal amount, String paymentMethod,
                                        PaymentDetailsDTO paymentDetails, String orderNumber) {
        try {
            PaymentResult result;

            switch (paymentMethod.toUpperCase()) {
                case "STRIPE":
                case "CREDIT_CARD":
                    result = processStripePayment(amount, paymentDetails, orderNumber);
                    break;
                case "PAYPAL":
                    result = processPayPalPayment(amount, paymentDetails, orderNumber);
                    break;
                case "COD":
                    result = processCODPayment(amount, orderNumber);
                    break;
                default:
                    result = new PaymentResult(false, "Unsupported payment method", null);
            }

            // Save payment record
            savePaymentRecord(result, amount, paymentMethod, orderNumber);

            return result;

        } catch (Exception e) {
            return new PaymentResult(false, "Payment processing failed: " + e.getMessage(), null);
        }
    }

    private PaymentResult processStripePayment(BigDecimal amount, PaymentDetailsDTO details, String orderNumber) {
        // Stripe payment processing (sandbox/test mode)
        // In production, you would use Stripe SDK
        try {
            // Simulate Stripe API call
            if (isValidCreditCard(details.getCardNumber())) {
                String transactionId = "stripe_" + UUID.randomUUID().toString().substring(0, 12);
                return new PaymentResult(true, "Payment successful", transactionId);
            } else {
                return new PaymentResult(false, "Invalid credit card", null);
            }
        } catch (Exception e) {
            return new PaymentResult(false, "Stripe payment failed: " + e.getMessage(), null);
        }
    }

    private PaymentResult processPayPalPayment(BigDecimal amount, PaymentDetailsDTO details, String orderNumber) {
        // PayPal payment processing (sandbox/test mode)
        try {
            // Simulate PayPal API call
            if (details.getPaypalEmail() != null && details.getPaypalEmail().contains("@")) {
                String transactionId = "paypal_" + UUID.randomUUID().toString().substring(0, 12);
                return new PaymentResult(true, "PayPal payment successful", transactionId);
            } else {
                return new PaymentResult(false, "Invalid PayPal email", null);
            }
        } catch (Exception e) {
            return new PaymentResult(false, "PayPal payment failed: " + e.getMessage(), null);
        }
    }

    private PaymentResult processCODPayment(BigDecimal amount, String orderNumber) {
        // Cash on Delivery - always successful but pending
        String transactionId = "cod_" + UUID.randomUUID().toString().substring(0, 8);
        return new PaymentResult(true, "COD order created", transactionId);
    }

    private void savePaymentRecord(PaymentResult result, BigDecimal amount,
                                   String paymentMethod, String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(PaymentMethod.valueOf(paymentMethod.toUpperCase()));
        payment.setAmount(amount);
        payment.setTransactionId(result.getTransactionId());
        payment.setGatewayResponse(result.getMessage());

        if (result.isSuccess()) {
            payment.setStatus(paymentMethod.equals("COD") ? PaymentStatus.PENDING : PaymentStatus.COMPLETED);
            payment.setPaidAt(LocalDateTime.now());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        paymentRepository.save(payment);
    }

    public PaymentResult initiateRefund(Order order) {
        // Refund processing logic
        try {
            Payment originalPayment = order.getPayments().stream()
                    .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No successful payment found"));

            // Create refund record
            Payment refund = new Payment();
            refund.setOrder(order);
            refund.setPaymentMethod(originalPayment.getPaymentMethod());
            refund.setAmount(originalPayment.getAmount().negate()); // Negative amount for refund
            refund.setStatus(PaymentStatus.REFUNDED);
            refund.setTransactionId("refund_" + UUID.randomUUID().toString().substring(0, 8));
            refund.setGatewayResponse("Refund processed");
            refund.setPaidAt(LocalDateTime.now());

            paymentRepository.save(refund);

            return new PaymentResult(true, "Refund processed successfully", refund.getTransactionId());

        } catch (Exception e) {
            return new PaymentResult(false, "Refund failed: " + e.getMessage(), null);
        }
    }

    private boolean isValidCreditCard(String cardNumber) {
        // Simple credit card validation
        if (cardNumber == null || cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }

        // Remove spaces and check if all digits
        String cleanCard = cardNumber.replaceAll("\\s", "");
        return cleanCard.matches("\\d+");
    }
}
