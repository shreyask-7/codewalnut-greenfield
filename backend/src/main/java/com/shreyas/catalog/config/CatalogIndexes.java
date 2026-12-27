package com.shreyas.catalog.config;

import com.shreyas.catalog.model.Product;

import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

@Component
public class CatalogIndexes implements CommandLineRunner {

    private final MongoTemplate mongoTemplate;

    public CatalogIndexes(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {

        mongoTemplate.indexOps(Product.class).ensureIndex(
                new Index()
                        .on("active", Sort.Direction.ASC)
                        .on("nameKey", Sort.Direction.ASC)
                        .on("_id", Sort.Direction.ASC)
                        .named("idx_active_name_id")
        );

        mongoTemplate.indexOps(Product.class).ensureIndex(
                new Index()
                        .on("active", Sort.Direction.ASC)
                        .on("category", Sort.Direction.ASC)
                        .on("nameKey", Sort.Direction.ASC)
                        .on("_id", Sort.Direction.ASC)
                        .named("idx_active_category_name_id")
        );
    }
}