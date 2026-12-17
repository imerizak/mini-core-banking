package com.imerizak.minicorebanking.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.imerizak.minicorebanking.dto.result.AccountView;

import java.util.UUID;

public record GetAccountResponse(
        UUID id,
        String iban,
        @JsonProperty("owner_name") String ownerName,
        String currency,
        String status,
        String balance
) {

    public static GetAccountResponse from(AccountView view) {
        return new GetAccountResponse(
                view.accountId().value(),
                view.iban().value(),
                view.ownerName(),
                view.balance().currency().getCurrencyCode(),
                view.status().name(),
                view.balance().amount().toPlainString());
    }
}