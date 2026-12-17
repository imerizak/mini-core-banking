package com.imerizak.minicorebanking.api.dto;

import com.imerizak.minicorebanking.dto.result.AccountView;

import java.util.UUID;

public record PostAccountResponse(UUID id,
                                  String iban,
                                  String ownerName,
                                  String currency,
                                  String status,
                                  String balance) {



    public static PostAccountResponse from(AccountView view) {
        return new PostAccountResponse(
                view.accountId().value(),
                view.iban().value(),
                view.ownerName(),
                view.balance().currency().getCurrencyCode(),
                view.status().name(),
                view.balance().amount().toString()
        );
    }
}
