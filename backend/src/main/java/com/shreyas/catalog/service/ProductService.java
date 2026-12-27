package com.shreyas.catalog.service;

import com.shreyas.catalog.dto.ProductSearchResponse;
import com.shreyas.catalog.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> CATEGORIES =
            Set.of("TOOLS", "OFFICE", "ELECTRONICS");

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductSearchResponse search(
            String q,
            String category,
            int page,
            int size
    ) {

        String prefix = q.trim().toLowerCase(Locale.ROOT);
        String normalizedCategory = category.trim();

        // Validate inputs.
        if (prefix.length() > 80) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Query must not exceed 80 characters"
            );
        }

        if (!normalizedCategory.isEmpty()
                && !CATEGORIES.contains(normalizedCategory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category"
            );
        }

        if (page < 0 || page > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be between 0 and 1000"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Size must be between 1 and 100"
            );
        }

        // Fetch matching records from MongoDB.
        var result = repository.search(
                prefix, normalizedCategory, page, size
        );

        // Convert database models to public DTOs.
        var items = result.products().stream()
                .map(p -> new ProductSearchResponse.ProductItem(
                        p.getId(),
                        p.getName(),
                        p.getCategory(),
                        p.getPriceCents()
                ))
                .toList();

        long totalPages =
                (result.total() + size - 1) / size;

        return new ProductSearchResponse(
                items,
                page,
                size,
                result.total(),
                totalPages
        );
    }
}