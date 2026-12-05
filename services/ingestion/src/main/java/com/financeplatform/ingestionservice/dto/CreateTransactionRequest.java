package com.financeplatform.ingestionservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The shape of the JSON body a client sends to POST /transactions.
 * A record is an immutable data holder: Java generates the constructor,
 * accessors (accountId(), amount(), ...), equals, hashCode and toString.
 * The validation annotations are checked before our code runs.
 */
public record CreateTransactionRequest(
    @NotBlank @Size(max = 50) String accountId,

    // Positive only for now; debits/credits can be modelled later
    @NotNull @Positive @Digits(integer = 15, fraction = 4) // matches NUMERIC(19,4) in the database
    BigDecimal amount,

    @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "must be a 3-letter uppercase ISO code, e.g. MYR") String currency,

    @Size(max = 200) String merchant,

    @NotNull Instant occurredAt) {
}
