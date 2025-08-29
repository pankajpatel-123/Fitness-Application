// exceptions/UserNotFoundException.java
package com.example.activityservice.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}

