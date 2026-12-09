package com.martialartssystem.exception;

public class ResourceNotFoundException extends RuntimeException {

    public static final String ERROR_CODE = "RESOURCE_NOT_FOUND";

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(resourceName + " không tồn tại với mã định danh: " + identifier);
    }

    public String getErrorCode() {
        return ERROR_CODE;
    }
}
