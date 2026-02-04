package com.example.api.config;

import com.example.api.model.PricingInfo;
import com.example.api.repository.PricingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

/**
 * Configuration class that initializes the MongoDB database with sample pricing data.
 * This runs on application startup to ensure consistent test data is available.
 */
@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initializePricingData(PricingRepository pricingRepository) {
        return args -> {
            logger.info("Initializing pricing data...");

            // Clear existing data
            pricingRepository.deleteAll();

            // Create sample pricing data that matches the mock product catalog
            List<PricingInfo> pricingData = List.of(
                    new PricingInfo("PROD-001", new BigDecimal("79.99"), "USD"),
                    new PricingInfo("PROD-002", new BigDecimal("149.99"), "USD"),
                    new PricingInfo("PROD-003", new BigDecimal("49.99"), "USD"),
                    new PricingInfo("PROD-004", new BigDecimal("89.99"), "USD"),
                    new PricingInfo("PROD-005", new BigDecimal("39.99"), "USD")
            );

            // Save all pricing data
            List<PricingInfo> savedPricing = pricingRepository.saveAll(pricingData);

            logger.info("Initialized {} pricing records:", savedPricing.size());
            savedPricing.forEach(pricing -> 
                    logger.info("  - {}: {} {}", 
                            pricing.getProductId(), 
                            pricing.getPrice(), 
                            pricing.getCurrency()));
        };
    }
}
