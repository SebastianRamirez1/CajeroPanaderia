package com.panaderia.cajero.api;

import com.panaderia.cajero.model.Product;
import com.panaderia.cajero.service.CatalogService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductApiController {

    private final CatalogService catalogService;

    public ProductApiController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<Map<String, Object>> products() {
        return catalogService.findAllActiveProducts().stream()
                .map(this::toResponse)
                .toList();
    }

    private Map<String, Object> toResponse(Product product) {
        return Map.of(
                "id", product.getId(),
                "sku", product.getSku(),
                "name", product.getName(),
                "description", product.getDescription() == null ? "" : product.getDescription(),
                "price", product.getPrice(),
                "stock", product.getStock(),
                "category", product.getCategory().getName()
        );
    }
}
