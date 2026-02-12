// BulkProductController
package com.ecommerce.controller;

import com.ecommerce.dto.BulkOperationRequest;
import com.ecommerce.dto.BulkOperationResult;
import com.ecommerce.service.BulkProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products/bulk")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class BulkProductController {

    @Autowired
    private BulkProductService bulkProductService;

    @PostMapping("/update-prices")
    public ResponseEntity<BulkOperationResult> bulkUpdatePrices(
            @RequestBody BulkOperationRequest request) {

        BulkOperationResult result = bulkProductService.bulkUpdatePrices(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/update-stock")
    public ResponseEntity<BulkOperationResult> bulkUpdateStock(
            @RequestParam List<Long> productIds,
            @RequestParam int stockAdjustment) {

        BulkOperationResult result = bulkProductService.bulkUpdateStock(productIds, stockAdjustment);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/update-status")
    public ResponseEntity<BulkOperationResult> bulkUpdateStatus(
            @RequestParam List<Long> productIds,
            @RequestParam boolean isActive) {

        BulkOperationResult result = bulkProductService.bulkUpdateStatus(productIds, isActive);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/import")
    public ResponseEntity<BulkOperationResult> bulkImportProducts(
            @RequestParam("file") MultipartFile file) {

        BulkOperationResult result = bulkProductService.bulkImportProducts(file);
        return ResponseEntity.ok(result);
    }
}
