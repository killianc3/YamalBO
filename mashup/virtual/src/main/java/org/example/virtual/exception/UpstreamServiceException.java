package org.example.virtual.exception;

import org.springframework.http.HttpStatus;

public class UpstreamServiceException extends VirtualServiceException {

    public UpstreamServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_GATEWAY;
    }
}
