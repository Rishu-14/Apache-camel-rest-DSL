package com.example.camel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring Boot Application entry point for Camel REST DSL
 * 
 * This application demonstrates:
 * - REST DSL endpoints using camel-servlet
 * - pollEnrich for reading JSON files
 * - Direct routes for internal communication
 * - Dynamic headers and content-type handling
 * - File operations (read/write)
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.example.camel"})
public class CamelRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(CamelRestApplication.class, args);
    }
}
