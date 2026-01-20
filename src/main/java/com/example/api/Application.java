package com.example.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Java RESTful API Proof of Concept.
 * 
 * This application demonstrates a simple REST API using Spring Boot
 * with MongoDB as the NoSQL data store.
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
