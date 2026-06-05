package com.glace.backend.exception;

public class XtreamAuthException extends RuntimeException {

    public XtreamAuthException(String message) {
        super(message);
    }

    public XtreamAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
