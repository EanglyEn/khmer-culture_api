package com.khmerculture.api.common;

/** Thrown when a requested resource does not exist. Returned to the client as 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Object id) {
        super(resource + " " + id + " not found");
    }

    public NotFoundException(String message) {
        super(message);
    }
}
