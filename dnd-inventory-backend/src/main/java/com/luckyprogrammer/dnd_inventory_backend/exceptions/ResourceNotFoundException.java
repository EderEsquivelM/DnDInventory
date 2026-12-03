package com.luckyprogrammer.dnd_inventory_backend.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Object id) {
        super(resourceName + "con id " + id + " no encontrado");
    }
}
