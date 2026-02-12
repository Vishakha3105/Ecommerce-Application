package com.ecommerce.service;

import com.ecommerce.dto.BulkOperationRequest;
import com.ecommerce.dto.BulkOperationResult;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class BulkProductService {

    @Autowired
    private ProductRepository productRepository;

    public BulkOperationResult bulkUpdatePrices(BulkOperationRequest request) {
        BulkOperationResult result = new BulkOperationResult();
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        try {
            List<Product> products = productRepository.findAllById(request.getProductIds());

            for (Product product : products) {
                try {
                    BigDecimal newPrice = calculateNewPrice(product.getPrice(), request);
                    product.setPrice(newPrice);
                    productRepository.save(product);
                    successCount++;
                } catch (Exception e) {
                    errors.add("Failed to update product " + product.getId() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            errors.add("Bulk operation failed: " + e.getMessage());
        }

        result.setSuccessCount(successCount);
        result.setErrorCount(errors.size());
        result.setErrors(errors);
        result.setSuccess(errors.isEmpty());

        return result;
    }

    public BulkOperationResult bulkUpdateStock(List<Long> productIds, int stockAdjustment) {
        BulkOperationResult result = new BulkOperationResult();
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        try {
            List<Product> products = productRepository.findAllById(productIds);

            for (Product product : products) {
                try {
                    int newStock = Math.max(0, product.getStockQuantity() + stockAdjustment);
                    product.setStockQuantity(newStock);
                    productRepository.save(product);
                    successCount++;
                } catch (Exception e) {
                    errors.add("Failed to update stock for product " + product.getId() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            errors.add("Bulk stock update failed: " + e.getMessage());
        }

        result.setSuccessCount(successCount);
        result.setErrorCount(errors.size());
        result.setErrors(errors);
        result.setSuccess(errors.isEmpty());

        return result;
    }

    public BulkOperationResult bulkUpdateStatus(List<Long> productIds, boolean isActive) {
        BulkOperationResult result = new BulkOperationResult();
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        try {
            List<Product> products = productRepository.findAllById(productIds);

            for (Product product : products) {
                try {
                    product.setIsActive(isActive);
                    productRepository.save(product);
                    successCount++;
                } catch (Exception e) {
                    errors.add("Failed to update status for product " + product.getId() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            errors.add("Bulk status update failed: " + e.getMessage());
        }

        result.setSuccessCount(successCount);
        result.setErrorCount(errors.size());
        result.setErrors(errors);
        result.setSuccess(errors.isEmpty());

        return result;
    }

    public BulkOperationResult bulkImportProducts(MultipartFile file) {
        BulkOperationResult result = new BulkOperationResult();

        try {
            // CSV import logic would go here
            // For now, return a placeholder result
            result.setSuccessCount(0);
            result.setErrorCount(0);
            result.setSuccess(true);
            result.getErrors().add("CSV import not yet implemented");

        } catch (Exception e) {
            result.setSuccess(false);
            result.getErrors().add("Import failed: " + e.getMessage());
        }

        return result;
    }

    private BigDecimal calculateNewPrice(BigDecimal currentPrice, BulkOperationRequest request) {
        switch (request.getOperation()) {
            case "INCREASE_PERCENTAGE":
                return currentPrice.multiply(BigDecimal.ONE.add(request.getValue().divide(BigDecimal.valueOf(100))));
            case "DECREASE_PERCENTAGE":
                return currentPrice.multiply(BigDecimal.ONE.subtract(request.getValue().divide(BigDecimal.valueOf(100))));
            case "INCREASE_AMOUNT":
                return currentPrice.add(request.getValue());
            case "DECREASE_AMOUNT":
                return currentPrice.subtract(request.getValue());
            case "SET_PRICE":
                return request.getValue();
            default:
                throw new IllegalArgumentException("Unknown operation: " + request.getOperation());
        }
    }
}
