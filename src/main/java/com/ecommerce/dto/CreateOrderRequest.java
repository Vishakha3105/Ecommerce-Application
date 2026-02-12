package com.ecommerce.dto;

public class CreateOrderRequest {
    private Long userId;
    private ShippingAddressDTO shippingAddress;
    private ShippingAddressDTO billingAddress; // Optional - uses shipping if null
    private String paymentMethod;
    private PaymentDetailsDTO paymentDetails;
    private String shippingMethod = "STANDARD";
    private String discountCode;
    private String orderNotes;

    public CreateOrderRequest() {}

    // All getters and setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public ShippingAddressDTO getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(ShippingAddressDTO shippingAddress) { this.shippingAddress = shippingAddress; }

    public ShippingAddressDTO getBillingAddress() { return billingAddress; }
    public void setBillingAddress(ShippingAddressDTO billingAddress) { this.billingAddress = billingAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public PaymentDetailsDTO getPaymentDetails() { return paymentDetails; }
    public void setPaymentDetails(PaymentDetailsDTO paymentDetails) { this.paymentDetails = paymentDetails; }

    public String getShippingMethod() { return shippingMethod; }
    public void setShippingMethod(String shippingMethod) { this.shippingMethod = shippingMethod; }

    public String getDiscountCode() { return discountCode; }
    public void setDiscountCode(String discountCode) { this.discountCode = discountCode; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }
}