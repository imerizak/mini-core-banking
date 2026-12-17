package com.imerizak.minicorebanking.domain.exception;

import com.imerizak.minicorebanking.domain.model.AccountId;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(AccountId message) {
        super("Account not found: " + message);
    }
}
