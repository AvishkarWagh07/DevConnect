package com.devconnect.DevConnect.exception;

// thrown when a create or update would break a uniqueness rule (email, phone, project title)
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s : %s", resourceName, fieldName, fieldValue));
    }
}
