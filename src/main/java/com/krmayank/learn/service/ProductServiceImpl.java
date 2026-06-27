package com.krmayank.learn.service;

import com.krmayank.learn.model.Product;
import com.krmayank.learn.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link ProductService}.
 *
 * <p>Constructor injection is used intentionally — it makes dependencies explicit, enables
 * easy unit-testing without a Spring context, and avoids the pitfalls of field injection.
 */
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @Override
    public Optional<Product> getProductById(long id) {
        return repository.findById(id);
    }

    @Override
    public Product createProduct(Product product) {
        return repository.save(product);
    }

    @Override
    public Optional<Product> updateProduct(long id, Product product) {
        return repository.update(id, product);
    }

    @Override
    public boolean deleteProduct(long id) {
        return repository.deleteById(id);
    }
}
