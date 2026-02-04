package com.example.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * MongoDB entity representing pricing information for a product.
 * Stored in the "product_pricing" collection.
 */
@Document(collection = "product_pricing")
public class PricingInfo {

    @Id
    private String id;

    @NotBlank(message = "Product ID is required")
    @Indexed(unique = true)
    private String productId;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @NotBlank(message = "Currency is required")
    private String currency;

    @LastModifiedDate
    private Instant lastUpdated;

    public PricingInfo() {
    }

    public PricingInfo(String productId, BigDecimal price, String currency) {
        this.productId = productId;
        this.price = price;
        this.currency = currency;
        this.lastUpdated = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PricingInfo that = (PricingInfo) o;
        return Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return "PricingInfo{" +
                "id='" + id + '\'' +
                ", productId='" + productId + '\'' +
                ", price=" + price +
                ", currency='" + currency + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
