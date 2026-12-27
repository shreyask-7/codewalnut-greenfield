package com.shreyas.catalog.config;

import com.shreyas.catalog.model.Product;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final MongoTemplate mongoTemplate;

    public DataSeeder(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {

        List<Product> products = List.of(
                new Product("FIX-001", "Alpha Drill", "TOOLS", 10000, true),
                new Product("FIX-002", "Alpha Drill", "TOOLS", 12000, true),
                new Product("FIX-003", "Alpha Driver", "TOOLS", 8500, true),
                new Product("FIX-004", "Alpha Hidden", "TOOLS", 15000, false),
                new Product("FIX-005", "A+B Adapter", "ELECTRONICS", 2999, true),
                new Product("FIX-006", "AB Adapter", "ELECTRONICS", 2499, true),
                new Product("FIX-007", "Alpha Notebook", "OFFICE", 1599, true)
        );

        int inserted = 0;

        for (Product product : products) {

            Query query = Query.query(
                    Criteria.where("_id").is(product.getId())
            );

            if (!mongoTemplate.exists(query, Product.class)) {
                mongoTemplate.insert(product);
                inserted++;
            }
        }

        System.out.println("Inserted " + inserted + " sample products.");
    }
}