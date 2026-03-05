package com.haleluque.nu.risk.engine.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Result of risk validation for a transaction.
 * Pure domain, no Spring annotations.
 */
public record RiskValidation(
        String transactionId,
        RiskStatus status,
        String reason,
        Instant timestamp
) {
    public RiskValidation {
        Objects.requireNonNull(transactionId, "transactionId cannot be null");
        Objects.requireNonNull(status, "status cannot be null");
        Objects.requireNonNull(reason, "reason cannot be null");
        Objects.requireNonNull(timestamp, "timestamp cannot be null");
    }
}
