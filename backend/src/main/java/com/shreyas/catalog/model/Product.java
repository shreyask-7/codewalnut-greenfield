package com.shreyas.catalog.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Locale;

@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;
    private String nameKey;
    private String category;
    private int priceCents;
    private boolean active;

    public Product() {
    }

    public Product(String id, String name, String category,
                   int priceCents, boolean active) {
        this.id = id;
        this.name = name;
        this.nameKey = name.toLowerCase(Locale.ROOT);
        this.category = category;
        this.priceCents = priceCents;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getCategory() {
        return category;
    }

    public int getPriceCents() {
        return priceCents;
    }

    public boolean isActive() {
        return active;
    }
}