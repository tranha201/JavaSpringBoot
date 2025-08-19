package org.example.demo2.exception;

public class ObjectAlreadyExistsException extends RuntimeException {
    String resourceName;
    String fieldName;
    String fieldValue;


    public ObjectAlreadyExistsException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s %s: '%s' already exists", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
}
