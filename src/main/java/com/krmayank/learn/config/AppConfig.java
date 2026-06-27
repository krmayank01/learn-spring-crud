package com.krmayank.learn.config;

import com.krmayank.learn.repository.InMemoryProductRepository;
import com.krmayank.learn.repository.ProductRepository;
import com.krmayank.learn.service.ProductService;
import com.krmayank.learn.service.ProductServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Pure-Java Spring MVC configuration — no XML required.
 *
 * <p>{@code @EnableWebMvc} registers the full MVC infrastructure (HandlerMappings,
 * HandlerAdapters, Jackson message converters, etc.) equivalent to
 * {@code <mvc:annotation-driven />} in XML.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.krmayank.learn.controller")
public class AppConfig implements WebMvcConfigurer {

    @Bean
    public ProductRepository productRepository() {
        return new InMemoryProductRepository();
    }

    @Bean
    public ProductService productService(ProductRepository productRepository) {
        return new ProductServiceImpl(productRepository);
    }
}
