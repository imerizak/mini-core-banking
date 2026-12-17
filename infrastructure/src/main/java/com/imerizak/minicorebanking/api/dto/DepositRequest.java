package com.imerizak.minicorebanking.api.dto;

import java.math.BigDecimal;

public record DepositRequest(BigDecimal amount) {
}
