package com.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

public class BulkOperationRequest {
    private List<Long> productIds;
    private String operation; // INCREASE_PERCENTAGE, DECREASE_PERCENTAGE, etc.
    private BigDecimal value;

    public BulkOperationRequest() {}

    // Getters and setters
    public List<Long> getProductIds() { return productIds; }
    public void setProductIds(List<Long> productIds) { this.productIds = productIds; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
}
