package com.example.api.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * DTO representing the aggregated product response.
 * Combines data from the internal Product Details API and the pricing data store.
 */
public class ProductResponse {

    private String productId;
    private String name;
    private BigDecimal price;
    private String currency;

    public ProductResponse() {
    }

    public ProductResponse(String productId, String name, BigDecimal price, String currency) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.currency = currency;
    }

    // Builder pattern for convenience
    public static Builder builder() {
        return new Builder();
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductResponse that = (ProductResponse) o;
        return Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return "ProductResponse{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", currency='" + currency + '\'' +
                '}';
    }

    public static class Builder {
        private String productId;
        private String name;
        private BigDecimal price;
        private String currency;

        public Builder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public ProductResponse build() {
            return new ProductResponse(productId, name, price, currency);
        }
    }
}
