package com.example.camel.routes;

import com.example.camel.User;
import com.example.camel.processor.DynamicHeaderProcessor;
import com.example.camel.processor.ResponseEnrichmentProcessor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * REST DSL Route Configuration
 * 
 * This route demonstrates:
 * 1. REST endpoints definition using camel-servlet
 * 2. JSON binding and marshalling
 * 3. Integration with backend routes via direct: component
 * 4. Dynamic header processing
 * 5. Content-type handling
 * 
 * Request Flow:
 * HTTP Request -> REST endpoint -> Direct route -> Business logic -> Response
 */
@Component
public class RestRoute extends RouteBuilder {

    @Autowired
    private DynamicHeaderProcessor dynamicHeaderProcessor;

    @Autowired
    private ResponseEnrichmentProcessor responseEnrichmentProcessor;

    @Override
    public void configure() throws Exception {
        
        // REST Configuration
        restConfiguration()
                .component("servlet")
                .host("localhost")
                .port(8080)
                .contextPath("api")
                .bindingMode(RestBindingMode.json)
                .enableCORS(true)
                .corsHeaderProperty("Access-Control-Allow-Origin", "*")
                .corsHeaderProperty("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE")
                .corsHeaderProperty("Access-Control-Allow-Headers", "Content-Type,X-Correlation-ID");

        // GET /users/{id}
        rest("/users").description("User Management Service")
                .get("/{id}").description("Get user by ID")
                .to("direct:rest-get-user");

        // GET /users/all
        rest("/users")
                .get("/all").description("Get all users")
                .to("direct:rest-get-all-users");

        // POST /users
        rest("/users")
                .post().description("Create new user")
                .type(User.class)
                .to("direct:rest-create-user");

        // PUT /users/{id}
        rest("/users")
                .put("/{id}").description("Update user")
                .type(User.class)
                .to("direct:rest-update-user");

        // Route: GET /users/{id}
        from("direct:rest-get-user")
                .routeId("get-user-by-id")
                .process(dynamicHeaderProcessor)
                .log("Incoming GET request for user: ${header.id}")
                .setHeader("filename", simple("user-${header.id}.json"))
                .to("direct:read-user-from-file")
                .process(responseEnrichmentProcessor);

        // Route: GET /users/all
        from("direct:rest-get-all-users")
                .routeId("get-all-users")
                .process(dynamicHeaderProcessor)
                .log("Fetching all users using pollEnrich")
                .setHeader("filename", constant("all-users.json"))
                .pollEnrich("file:data/input?noop=true&fileName=all-users.json", 2000)
                .log("Response body: ${body}")
                .process(responseEnrichmentProcessor);

        // Route: POST /users
        from("direct:rest-create-user")
                .routeId("create-user")
                .process(dynamicHeaderProcessor)
                .log("Creating user: ${body}")
                .setHeader("generated-id", simple("${date:now:yyyyMMddHHmmssSSS}"))
                .to("direct:write-user-to-file")
                .process(responseEnrichmentProcessor);

        // Route: PUT /users/{id}
        from("direct:rest-update-user")
                .routeId("update-user")
                .process(dynamicHeaderProcessor)
                .log("Updating user: ${header.id}")
                .setHeader("userId", simple("${header.id}"))
                .to("direct:update-user-file")
                .process(responseEnrichmentProcessor);
    }
}
