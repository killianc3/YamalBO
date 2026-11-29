package org.example.virtual.exception;

import org.springframework.http.HttpStatus;

public class MovieNotFoundException extends VirtualServiceException {

    public MovieNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
