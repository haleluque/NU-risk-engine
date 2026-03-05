package com.haleluque.nu.risk.engine.infrastructure.adapter.input.messaging.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Infrastructure DTO for messages received from topic payment-events.
 */
public record PaymentEventPayload(
        @JsonProperty("transactionId") String transactionId,
        @JsonProperty("amount") BigDecimal amount
) {
    @JsonCreator
    public PaymentEventPayload {
    }
}
