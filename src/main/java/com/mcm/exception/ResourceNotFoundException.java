package com.mcm.exception;

/**
 * ==============================================================================
 * ResourceNotFoundException
 * ==============================================================================
 * Responsibility:
 * Custom unchecked runtime exception thrown whenever an entity or resource
 * with a specified identifier cannot be found in the system.
 *
 * Laravel Equivalent:
 * Equivalent to Laravel's ModelNotFoundException (thrown by Model::findOrFail($id)).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s with ID %d was not found", resourceName, id));
    }
}
