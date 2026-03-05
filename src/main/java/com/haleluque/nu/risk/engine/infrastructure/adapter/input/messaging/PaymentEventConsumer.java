package com.haleluque.nu.risk.engine.infrastructure.adapter.input.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haleluque.nu.risk.engine.domain.RiskService;
import com.haleluque.nu.risk.engine.domain.RiskValidation;
import com.haleluque.nu.risk.engine.infrastructure.adapter.input.messaging.dto.PaymentEventPayload;
import com.haleluque.nu.risk.engine.infrastructure.adapter.output.messaging.RiskDecisionProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Input adapter: consumes payment events from topic payment-events.
 * If the message format is invalid, the error is logged and the flow is not broken.
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private static final String TOPIC_PAYMENT_EVENTS = "payment-events";

    private final ObjectMapper objectMapper;
    private final RiskService riskService;
    private final RiskDecisionProducer riskDecisionProducer;

    public PaymentEventConsumer(ObjectMapper objectMapper,
                                RiskService riskService,
                                RiskDecisionProducer riskDecisionProducer) {
        this.objectMapper = objectMapper;
        this.riskService = riskService;
        this.riskDecisionProducer = riskDecisionProducer;
    }

    @KafkaListener(topics = TOPIC_PAYMENT_EVENTS, groupId = "nu-risk-engine")
    public void consume(String message) {
        log.info("Received message from topic {}: payload={}", TOPIC_PAYMENT_EVENTS, message);

        PaymentEventPayload payload = parsePayload(message);
        if (payload == null) {
            return;
        }

        log.info("Processing transaction: transactionId={}, amount={}",
                payload.transactionId(), payload.amount());

        RiskValidation validation = riskService.evaluate(payload.transactionId(), payload.amount());

        log.info("Risk decision taken: transactionId={}, status={}, reason={}, timestamp={}",
                validation.transactionId(),
                validation.status(),
                validation.reason(),
                validation.timestamp());

        riskDecisionProducer.send(validation);
    }

    /**
     * Parses the message. If it has no valid transaction ID or other required data, discards and logs 'Invalid event received'.
     */
    private PaymentEventPayload parsePayload(String raw) {
        if (raw == null || raw.isBlank()) {
            log.error("Invalid event received");
            return null;
        }
        try {
            PaymentEventPayload payload = objectMapper.readValue(raw, PaymentEventPayload.class);
            if (!isValidTransactionId(payload.transactionId())) {
                log.error("Invalid event received");
                return null;
            }
            if (payload.amount() == null) {
                log.error("Invalid event received");
                return null;
            }
            return payload;
        } catch (Exception e) {
            log.error("Invalid event received");
            return null;
        }
    }

    private static boolean isValidTransactionId(String transactionId) {
        if (transactionId == null || transactionId.isBlank()) {
            return false;
        }
        try {
            java.util.UUID.fromString(transactionId.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
