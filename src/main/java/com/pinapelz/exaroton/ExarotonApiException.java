package com.pinapelz.exaroton;

public class ExarotonApiException extends Exception {
    public ExarotonApiException(String message) {
        super(message);
    }

    public ExarotonApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
