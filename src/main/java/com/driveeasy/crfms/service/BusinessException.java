package com.driveeasy.crfms.service;

/** Thrown when a business rule is broken. The message is shown to the user. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
