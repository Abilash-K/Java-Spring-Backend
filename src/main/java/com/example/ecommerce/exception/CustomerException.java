package com.example.ecommerce.exception;

public class CustomerException {

    // Thrown when a customer is not found by ID or email
    public static class CustomerNotFoundException extends RuntimeException {
        public CustomerNotFoundException(String message) {
            super(message);
        }
    }

    // Thrown when trying to register with an email that already exists
    public static class CustomerAlreadyExistsException extends RuntimeException {
        public CustomerAlreadyExistsException(String message) {
            super(message);
        }
    }

    // Thrown when customer input validation fails at the service level
    public static class InvalidCustomerDataException extends RuntimeException {
        public InvalidCustomerDataException(String message) {
            super(message);
        }
    }

    // Thrown when a customer operation is not authorized
    public static class CustomerNotAuthorizedException extends RuntimeException {
        public CustomerNotAuthorizedException(String message) {
            super(message);
        }
    }
}
