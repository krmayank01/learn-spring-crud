package com.krmayank.learn.repository;

import com.krmayank.learn.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for {@link Product} storage.
 *
 * <p>Defining an interface here follows the Dependency-Inversion Principle: the service layer
 * depends on this contract, not on a concrete storage technology. Swapping to a real database
 * later only requires a new implementation — no service changes needed.
 */
public interface ProductRepository {

    /** Returns all products. */
    List<Product> findAll();

    /** Finds a product by its id, or empty if not found. */
    Optional<Product> findById(long id);

    /** Persists a new product and returns it with its generated id. */
    Product save(Product product);

    /**
     * Replaces an existing product.
     *
     * @return the updated product, or empty if no product with that id exists.
     */
    Optional<Product> update(long id, Product product);

    /**
     * Removes a product by id.
     *
     * @return {@code true} if the product existed and was removed.
     */
    boolean deleteById(long id);
}
