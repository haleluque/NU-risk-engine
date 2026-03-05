package com.haleluque.nu.risk.engine.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Domain service that validates transaction risk by amount.
 * No Spring dependencies; pure domain logic.
 */
public final class RiskService {

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("10000");
    private static final String REJECT_REASON = "Amount exceeds daily limit";
    private static final String APPROVE_REASON = "OK";

    /**
     * Evaluates whether the transaction is fraudulent by amount.
     *
     * @param transactionId transaction identifier
     * @param amount         transaction amount
     * @return RiskValidation with APPROVED or REJECTED according to amount
     */
    public RiskValidation evaluate(String transactionId, BigDecimal amount) {
        Objects.requireNonNull(transactionId, "transactionId cannot be null");
        Objects.requireNonNull(amount, "amount cannot be null");

        Instant now = Instant.now();
        RiskStatus status;
        String reason;

        if (amount.compareTo(DAILY_LIMIT) > 0) {
            status = RiskStatus.REJECTED;
            reason = REJECT_REASON;
        } else {
            status = RiskStatus.APPROVED;
            reason = APPROVE_REASON;
        }

        return new RiskValidation(transactionId, status, reason, now);
    }
}
