package org.example.virtual.exception;

import org.springframework.http.HttpStatus;

public abstract class VirtualServiceException extends RuntimeException {

    protected VirtualServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public abstract HttpStatus getStatus();
}
