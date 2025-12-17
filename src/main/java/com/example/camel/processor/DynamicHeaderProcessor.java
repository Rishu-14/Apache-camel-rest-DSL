package com.example.camel.processor;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Processor to add dynamic headers to the exchange
 * Sets content-type and custom tracking headers
 */
@Component
public class DynamicHeaderProcessor implements Processor {
    private static final Logger log = LoggerFactory.getLogger(DynamicHeaderProcessor.class);

    @Override
    public void process(Exchange exchange) throws Exception {
        // Add content-type header
        exchange.getIn().setHeader("Content-Type", "application/json");
        
        // Add timestamp header
        exchange.getIn().setHeader("X-Timestamp", System.currentTimeMillis());
        
        // Add correlation ID if not present
        String correlationId = exchange.getIn().getHeader("X-Correlation-ID", String.class);
        if (correlationId == null) {
            correlationId = exchange.getExchangeId();
            exchange.getIn().setHeader("X-Correlation-ID", correlationId);
        }
        
        log.info("Dynamic headers added - Correlation ID: {}", correlationId);
    }
}
