package com.shreyas.catalog.controller;

import com.shreyas.catalog.dto.ProductSearchResponse;
import com.shreyas.catalog.service.ProductService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/search")
    public ProductSearchResponse search(
            @RequestParam(name = "q", defaultValue = "") String q,
            @RequestParam(name = "category", defaultValue = "") String category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return productService.search(q, category, page, size);
    }
}