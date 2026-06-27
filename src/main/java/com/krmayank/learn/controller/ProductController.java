package com.krmayank.learn.controller;

import com.krmayank.learn.model.Product;
import com.krmayank.learn.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller that exposes CRUD endpoints for {@link Product}.
 *
 * <p>Endpoint summary:
 * <pre>
 *  GET    /api/products          → list all products
 *  GET    /api/products/{id}     → get one product
 *  POST   /api/products          → create a product
 *  PUT    /api/products/{id}     → replace a product
 *  DELETE /api/products/{id}     → delete a product
 * </pre>
 *
 * <p>{@code @RestController} combines {@code @Controller} + {@code @ResponseBody}, so every
 * return value is serialised to JSON by Jackson automatically.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products — returns all products with 200 OK. */
    @GetMapping
    public List<Product> getAll() {
        return productService.getAllProducts();
    }

    /** GET /api/products/{id} — returns 200 OK or 404 Not Found. */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/products — creates a product.
     *
     * <p>Returns 201 Created with the saved product (including its generated id).
     */
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        Product saved = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * PUT /api/products/{id} — fully replaces an existing product.
     *
     * <p>Returns 200 OK on success, 404 Not Found if id does not exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable long id, @RequestBody Product product) {
        return productService.updateProduct(id, product)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/products/{id} — removes a product.
     *
     * <p>Returns 204 No Content on success, 404 Not Found if id does not exist.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (productService.deleteProduct(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
