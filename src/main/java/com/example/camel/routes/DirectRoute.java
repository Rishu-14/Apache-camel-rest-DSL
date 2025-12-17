package com.example.camel.routes;

import com.example.camel.User;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Direct Routes for Business Logic
 * 
 * These routes handle:
 * 1. Reading user data from JSON files
 * 2. Writing user data to JSON files
 * 3. Processing business logic
 * 4. Transforming data between formats
 * 
 * The "direct:" component is used for synchronous in-VM routing
 * These routes are called by REST endpoints and handle the actual logic
 */
@Component
public class DirectRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        // ============================================================
        // Direct Route: Read User from File
        // ============================================================
        from("direct:read-user-from-file")
                .routeId("direct-read-user")
                .log("Starting file read operation for: ${header.filename}")
                .choice()
                    .when(header("filename").isNotNull())
                        // Check if file exists
                        .log("Reading file: data/input/${header.filename}")
                        // Use File component to read
                        .to("file:data/input?noop=true")
                        .log("File content (raw): ${body}")
                        // Unmarshal JSON to User object
                        .unmarshal().json(com.fasterxml.jackson.databind.JsonNode.class)
                        .log("File unmarshalled successfully")
                    .otherwise()
                        .setBody(constant("{\"error\": \"filename not provided\"}"))
                        .setHeader("Content-Type", constant("application/json"))
                .end();

        // ============================================================
        // Direct Route: Write User to File
        // ============================================================
        from("direct:write-user-to-file")
                .routeId("direct-write-user")
                .log("Starting file write operation")
                // Cast body to User
                .convertBodyTo(User.class)
                .log("User data: ${body}")
                // Generate filename using user ID
                .setHeader("filename", simple("user-${header.generated-id}.json"))
                // Marshal to JSON
                .marshal().json()
                .log("User marshalled to JSON: ${body}")
                // Write to output directory
                .to("file:data/output?fileName=${header.filename}")
                .log("File written successfully")
                // Return success message
                .setBody(simple("{\"status\": \"success\", \"userId\": \"${header.generated-id}\"}"))
                .setHeader("Content-Type", constant("application/json"));

        // ============================================================
        // Direct Route: Update User File
        // ============================================================
        from("direct:update-user-file")
                .routeId("direct-update-user")
                .log("Updating user: ${header.userId}")
                .convertBodyTo(User.class)
                .log("Updated user data: ${body}")
                // Use the userId from header for filename
                .setHeader("filename", simple("user-${header.userId}.json"))
                .marshal().json()
                // Overwrite existing file
                .to("file:data/output?fileName=${header.filename}")
                .log("User updated successfully")
                .setBody(simple("{\"status\": \"updated\", \"userId\": \"${header.userId}\"}"))
                .setHeader("Content-Type", constant("application/json"));

        // ============================================================
        // Direct Route: Process Enrichment
        // ============================================================
        from("direct:enrich-data")
                .routeId("direct-enrich-data")
                .log("Enriching data from external source")
                // This demonstrates using pollEnrich in a direct route
                // Example: merge with data from another file source
                .pollEnrich("file:data/input?noop=true", 2000, (oldExchange, newExchange) -> {
                    String original = oldExchange.getIn().getBody(String.class);
                    String enriched = newExchange.getIn().getBody(String.class);
                    // Merge logic could go here
                    return oldExchange;
                })
                .log("Data enrichment completed");
    }
}
