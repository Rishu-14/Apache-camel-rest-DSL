package com.example.camel.processor;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Processor to enrich the response with additional metadata
 * This is used in the response path to add context information
 */
@Component
public class ResponseEnrichmentProcessor implements Processor {
    private static final Logger log = LoggerFactory.getLogger(ResponseEnrichmentProcessor.class);

    @Override
    public void process(Exchange exchange) throws Exception {
        String correlationId = exchange.getIn().getHeader("X-Correlation-ID", String.class);
        long timestamp = exchange.getIn().getHeader("X-Timestamp", Long.class);
        long processingTime = System.currentTimeMillis() - timestamp;
        
        // Add processing time to response
        exchange.getIn().setHeader("X-Processing-Time", processingTime + "ms");
        
        log.info("Response enriched - Processing Time: {}ms, Correlation ID: {}", 
                processingTime, correlationId);
    }
}
