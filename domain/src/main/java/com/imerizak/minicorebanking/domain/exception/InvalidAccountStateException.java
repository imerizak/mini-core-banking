package com.imerizak.minicorebanking.domain.exception;

public class InvalidAccountStateException extends RuntimeException{
    public InvalidAccountStateException(String message) {
        super(message);
    }
}
