package io.github.paulzzrx.petshop.service;

/**
 * Thrown when a business rule is broken (double booking, deleting a tutor that still has pets...).
 * Controllers catch it and show the message to the user.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
