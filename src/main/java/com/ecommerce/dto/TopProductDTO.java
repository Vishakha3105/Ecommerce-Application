package com.ecommerce.dto;

import java.math.BigDecimal;

public class TopProductDTO {
    private Long productId;
    private String productName;
    private Integer quantitySold;
    private Integer currentStock;
    private BigDecimal totalRevenue;

    public TopProductDTO() {}

    public TopProductDTO(Long productId, String productName, Integer quantitySold,
                         Integer currentStock, BigDecimal totalRevenue) {
        this.productId = productId;
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.currentStock = currentStock;
        this.totalRevenue = totalRevenue;
    }

    // All getters and setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getQuantitySold() { return quantitySold; }
    public void setQuantitySold(Integer quantitySold) { this.quantitySold = quantitySold; }

    public Integer getCurrentStock() { return currentStock; }
    public void setCurrentStock(Integer currentStock) { this.currentStock = currentStock; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
