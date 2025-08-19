package org.example.demo2.exception;

import lombok.Data;

@Data
public class ResourceNotFoundException extends RuntimeException {
//    private static final long serialVersionUID = 1L;

    String resourceName;
    String fieldName;
    long fieldValue;
    String fieldStringValue;

    public ResourceNotFoundException(String resourceName, String fieldName, long fieldValue) {
        super(String.format("%s not found with %s: %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public ResourceNotFoundException(String resourceName, String fieldName, String fieldStringValue) {
        super(String.format("%s not found with %s: %s", resourceName, fieldName, fieldStringValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldStringValue = fieldStringValue;
    }

    public ResourceNotFoundException(String resourceName){
        super(String.format("%s not found", resourceName));
        this.resourceName = resourceName;
    }
}
