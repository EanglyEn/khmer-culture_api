package com.khmerculture.api.common;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Object id) {
        super(resource + " " + id + " not found");
    }

    public NotFoundException(String message) {
        super(message);
    }
}
