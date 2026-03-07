package com.haleluque.nu.risk.engine.infrastructure.adapter.output.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.haleluque.nu.risk.engine.domain.RiskValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Objects;

/**
 * Output adapter: sends the risk decision to topic risk-events.
 */
@Component
public class RiskDecisionProducer {

    private static final Logger log = LoggerFactory.getLogger(RiskDecisionProducer.class);
    private static final String TOPIC_RISK_EVENTS = "risk-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public RiskDecisionProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void send(@NonNull RiskValidation validation) {
        try {
            String payload = objectMapper.writeValueAsString(validation);
            String key = Objects.requireNonNull(validation.transactionId(), "transactionId");
            kafkaTemplate.send(TOPIC_RISK_EVENTS, key, payload);
            log.info("Risk decision sent to {}: transactionId={}, status={}, reason={}",
                    TOPIC_RISK_EVENTS,
                    validation.transactionId(),
                    validation.status(),
                    validation.reason());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize RiskValidation for transactionId={}", validation.transactionId(), e);
        }
    }
}
