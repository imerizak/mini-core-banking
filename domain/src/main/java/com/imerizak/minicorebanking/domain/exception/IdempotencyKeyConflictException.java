package com.imerizak.minicorebanking.domain.exception;

public class IdempotencyKeyConflictException extends RuntimeException {
    public IdempotencyKeyConflictException(String idempotencyKey) {
        super("Idempotency key already used with a different deposit: " + idempotencyKey);
    }
}
