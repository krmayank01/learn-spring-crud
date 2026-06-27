package com.krmayank.learn.model;

/**
 * Simple domain model representing a Product.
 *
 * <p>Uses Java 21 records for concise, immutable value objects.
 * Jackson can serialise/deserialise records out-of-the-box.
 *
 * <p>For create/update requests the {@code id} will be {@code null}; the
 * repository assigns a generated id on save.
 */
public record Product(Long id, String name, String description, double price) {

    /**
     * Convenience factory used when creating a new product (no id yet).
     */
    public static Product of(String name, String description, double price) {
        return new Product(null, name, description, price);
    }

    /**
     * Returns a copy of this product with the supplied id.
     */
    public Product withId(long id) {
        return new Product(id, name, description, price);
    }
}
