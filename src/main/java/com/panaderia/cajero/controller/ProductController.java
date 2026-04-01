package com.panaderia.cajero.controller;

import com.panaderia.cajero.dto.ProductForm;
import com.panaderia.cajero.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ProductController {

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/productos")
    public String products(Model model) {
        if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", new ProductForm());
        }
        model.addAttribute("products", catalogService.findAllActiveProducts());
        model.addAttribute("categories", catalogService.findAllCategories());
        return "products";
    }

    @PostMapping("/productos")
    public String createProduct(@Valid @ModelAttribute("productForm") ProductForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("products", catalogService.findAllActiveProducts());
            model.addAttribute("categories", catalogService.findAllCategories());
            return "products";
        }

        catalogService.createProduct(form);
        return "redirect:/productos";
    }
}
