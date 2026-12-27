package com.shreyas.catalog.repository;

import com.shreyas.catalog.model.Product;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.regex.Pattern;

@Repository
public class ProductRepository {

    private final MongoTemplate mongoTemplate;

    public ProductRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public SearchResult search(
            String prefix,
            String category,
            int page,
            int size
    ) {

        // Only active products are searchable.
        Criteria criteria = Criteria.where("active").is(true);

        // Optional literal prefix search.
        if (!prefix.isEmpty()) {
            criteria.and("nameKey")
                    .regex("^" + Pattern.quote(prefix));
        }

        // Optional category filter.
        if (!category.isEmpty()) {
            criteria.and("category").is(category);
        }

        // Count matching products BEFORE pagination.
        Query countQuery = new Query(criteria);
        long total = mongoTemplate.count(countQuery, Product.class);

        // Sort and paginate inside MongoDB.
        Query searchQuery = new Query(criteria)
                .with(Sort.by(
                        Sort.Order.asc("nameKey"),
                        Sort.Order.asc("_id")
                ))
                .skip((long) page * size)
                .limit(size);

        List<Product> products =
                mongoTemplate.find(searchQuery, Product.class);

        return new SearchResult(products, total);
    }

    public record SearchResult(
            List<Product> products,
            long total
    ) {}
}