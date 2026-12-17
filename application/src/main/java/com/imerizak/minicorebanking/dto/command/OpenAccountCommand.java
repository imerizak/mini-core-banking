package com.imerizak.minicorebanking.dto.command;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenAccountCommand(@JsonProperty("owner_name") String ownerName) {
    public OpenAccountCommand(String ownerName) {
        this.ownerName = ownerName;
    }
}
