package com.krmayank.learn.controller;

import com.krmayank.learn.model.Product;
import com.krmayank.learn.repository.InMemoryProductRepository;
import com.krmayank.learn.service.ProductService;
import com.krmayank.learn.service.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain-JUnit tests for {@link ProductController} — no Spring context required.
 *
 * <p>Because the controller, service, and repository are wired with constructor injection,
 * we can create real instances here and test the full stack without mocking anything.
 * This demonstrates how clean dependency injection improves testability.
 */
class ProductControllerTest {

    private ProductController controller;

    @BeforeEach
    void setUp() {
        ProductService service = new ProductServiceImpl(new InMemoryProductRepository());
        controller = new ProductController(service);
    }

    @Test
    void createAndGetAll() {
        Product input = Product.of("Laptop", "16-inch display", 1299.99);
        ResponseEntity<Product> created = controller.create(input);

        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        assertEquals(1L, created.getBody().id());

        List<Product> all = controller.getAll();
        assertEquals(1, all.size());
    }

    @Test
    void getByIdReturnsNotFoundForMissingProduct() {
        ResponseEntity<Product> response = controller.getById(999L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateExistingProduct() {
        Product saved = controller.create(Product.of("Phone", "Flagship", 999.0)).getBody();
        assertNotNull(saved);

        Product replacement = new Product(null, "Phone Pro", "Upgraded flagship", 1199.0);
        ResponseEntity<Product> updated = controller.update(saved.id(), replacement);

        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertNotNull(updated.getBody());
        assertEquals("Phone Pro", updated.getBody().name());
        assertEquals(saved.id(), updated.getBody().id());
    }

    @Test
    void updateNonExistentProductReturnsNotFound() {
        ResponseEntity<Product> response =
                controller.update(42L, Product.of("Ghost", "Does not exist", 0.0));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteExistingProduct() {
        Product saved = controller.create(Product.of("Tablet", "10-inch", 499.0)).getBody();
        assertNotNull(saved);

        ResponseEntity<Void> deleted = controller.delete(saved.id());
        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());

        ResponseEntity<Product> fetched = controller.getById(saved.id());
        assertEquals(HttpStatus.NOT_FOUND, fetched.getStatusCode());
    }

    @Test
    void deleteNonExistentProductReturnsNotFound() {
        ResponseEntity<Void> response = controller.delete(999L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
