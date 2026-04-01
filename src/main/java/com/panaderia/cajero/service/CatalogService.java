package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.ProductForm;
import com.panaderia.cajero.model.Category;
import com.panaderia.cajero.model.Product;
import com.panaderia.cajero.repository.CategoryRepository;
import com.panaderia.cajero.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> findAllActiveProducts() {
        return productRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    public Product findActiveProductById(Long productId) {
        return productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));
    }

    @Transactional
    public Product createProduct(ProductForm form) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Categoria no encontrada"));

        Product product = new Product(
                form.getSku(),
                form.getName(),
                form.getDescription(),
                form.getPrice(),
                form.getStock(),
                category
        );

        return productRepository.save(product);
    }
}
