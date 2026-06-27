package com.krmayank.learn.repository;

import com.krmayank.learn.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe, in-memory implementation of {@link ProductRepository}.
 *
 * <p>Uses a {@link ConcurrentHashMap} as the store and an {@link AtomicLong} to
 * generate monotonically increasing ids — no database required for learning purposes.
 */
public class InMemoryProductRepository implements ProductRepository {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Product> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Product save(Product product) {
        long id = idSequence.getAndIncrement();
        Product saved = product.withId(id);
        store.put(id, saved);
        return saved;
    }

    @Override
    public Optional<Product> update(long id, Product product) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        Product updated = product.withId(id);
        store.put(id, updated);
        return Optional.of(updated);
    }

    @Override
    public boolean deleteById(long id) {
        return store.remove(id) != null;
    }
}
