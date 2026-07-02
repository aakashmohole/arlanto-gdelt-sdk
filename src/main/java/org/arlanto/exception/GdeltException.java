package org.arlanto.exception;

public class GdeltException extends RuntimeException{
    public GdeltException(String message) {
        super(message);
    }

    public GdeltException(String message, Throwable cause) {
        super(message, cause);
    }
}
