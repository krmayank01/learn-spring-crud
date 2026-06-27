package com.krmayank.learn.service;

import com.krmayank.learn.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for {@link Product} operations.
 *
 * <p>In this simple app the service mostly delegates to the repository, but it is the right
 * place to add validation, business rules, or cross-cutting concerns (e.g. events, caching)
 * without polluting the controller or the repository.
 */
public interface ProductService {

    List<Product> getAllProducts();

    Optional<Product> getProductById(long id);

    Product createProduct(Product product);

    Optional<Product> updateProduct(long id, Product product);

    boolean deleteProduct(long id);
}
