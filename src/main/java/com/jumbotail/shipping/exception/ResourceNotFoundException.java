package com.jumbotail.shipping.exception;

/**
 * Thrown when a requested entity (Customer, Seller, Product, Warehouse)
 * is not found in the database.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String entityName, Long id) {
        super(entityName + " not found with id: " + id);
    }
}
