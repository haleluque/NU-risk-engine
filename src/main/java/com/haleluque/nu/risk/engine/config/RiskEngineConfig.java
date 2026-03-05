package com.haleluque.nu.risk.engine.config;

import com.haleluque.nu.risk.engine.domain.RiskService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration that registers domain beans (without annotating the domain with Spring).
 */
@Configuration
public class RiskEngineConfig {

    @Bean
    public RiskService riskService() {
        return new RiskService();
    }
}
