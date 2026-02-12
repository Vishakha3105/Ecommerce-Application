package com.ecommerce.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkOperationResult {
    private boolean success;
    private int successCount;
    private int errorCount;
    private List<String> errors = new ArrayList<>();

    public BulkOperationResult() {}

    // Getters and setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getErrorCount() { return errorCount; }
    public void setErrorCount(int errorCount) { this.errorCount = errorCount; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}