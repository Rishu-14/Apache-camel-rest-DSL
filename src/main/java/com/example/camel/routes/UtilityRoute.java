package com.example.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Error Handling and Utility Routes
 * 
 * Demonstrates:
 * 1. Error handling strategies
 * 2. Logging routes
 * 3. Health check endpoint
 */
@Component
public class UtilityRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        // ============================================================
        // Error Handler Configuration
        // ============================================================
        errorHandler(deadLetterChannel("log:dead-letter?level=ERROR"));

        // ============================================================
        // Exception Handling
        // ============================================================
        onException(Exception.class)
                .handled(true)
                .log("ERROR in route ${routeId}: ${exception.message}")
                .setBody(simple("{\"error\": \"Internal server error\", \"details\": \"${exception.message}\"}"))
                .setHeader("Content-Type", constant("application/json"));

        // ============================================================
        // Health Check Route
        // ============================================================
        from("direct:health-check")
                .routeId("health-check")
                .log("Health check endpoint called")
                .setBody(constant("{\"status\": \"UP\", \"service\": \"Camel REST DSL\", \"timestamp\": \"" + System.currentTimeMillis() + "\"}"))
                .setHeader("Content-Type", constant("application/json"));
    }
}
