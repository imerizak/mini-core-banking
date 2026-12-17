package com.imerizak.minicorebanking.domain.exception;

import com.imerizak.minicorebanking.domain.model.Iban;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Iban iban) {
        super("Insufficient funds on account " + iban);
    }
}
