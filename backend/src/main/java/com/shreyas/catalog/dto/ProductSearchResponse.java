package com.shreyas.catalog.dto;

import java.util.List;

public record ProductSearchResponse(
        List<ProductItem> items,
        int page,
        int size,
        long total,
        long totalPages
) {
    public record ProductItem(
            String id,
            String name,
            String category,
    int priceCents
    ) {}
}