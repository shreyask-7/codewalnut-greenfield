package com.shreyas.catalog;

import com.shreyas.catalog.dto.ProductSearchResponse;
import com.shreyas.catalog.service.ProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import com.shreyas.catalog.model.Product;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductSearchIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void resetTestData() {
        mongoTemplate.remove(new Query(), Product.class);
        mongoTemplate.insertAll(List.of(
                new Product("FIX-001", "Alpha Drill", "TOOLS", 10000, true),
                new Product("FIX-002", "Alpha Drill", "TOOLS", 12000, true),
                new Product("FIX-003", "Alpha Driver", "TOOLS", 8500, true),
                new Product("FIX-004", "Alpha Hidden", "TOOLS", 15000, false),
                new Product("FIX-005", "A+B Adapter", "ELECTRONICS", 2999, true),
                new Product("FIX-006", "AB Adapter", "ELECTRONICS", 2499, true),
                new Product("FIX-007", "Alpha Notebook", "OFFICE", 1599, true)
        ));
    }

    @Test
    void filtersByPrefixAndCategory() {
        var result = productService.search(
                " ALPHA ", "TOOLS", 0, 20
        );

        assertEquals(3, result.total());

        var ids = result.items().stream()
                .map(ProductSearchResponse.ProductItem::id)
                .toList();

        assertEquals(
                List.of("FIX-001", "FIX-002", "FIX-003"),
                ids
        );
    }

    @Test
    void excludesInactiveProducts() {
        var result = productService.search(
                "Alpha Hidden", "", 0, 20
        );

        assertEquals(0, result.total());
        assertTrue(result.items().isEmpty());
    }

    @Test
    void treatsSpecialCharactersLiterally() {
        var result = productService.search(
                "A+B", "", 0, 20
        );

        assertEquals(1, result.total());
        assertEquals("FIX-005", result.items().get(0).id());

        var wildcard = productService.search(
                ".*", "", 0, 20
        );

        assertEquals(0, wildcard.total());
    }

    @Test
    void paginatesWithCorrectTotals() {
        var first = productService.search(
                "alpha", "TOOLS", 0, 2
        );

        assertEquals(2, first.items().size());
        assertEquals(3, first.total());
        assertEquals(2, first.totalPages());
        assertEquals("FIX-001", first.items().get(0).id());
        assertEquals("FIX-002", first.items().get(1).id());

        var second = productService.search(
                "alpha", "TOOLS", 1, 2
        );

        assertEquals(1, second.items().size());
        assertEquals("FIX-003", second.items().get(0).id());

        var third = productService.search(
                "alpha", "TOOLS", 2, 2
        );

        assertTrue(third.items().isEmpty());
        assertEquals(3, third.total());
    }

    @Test
    void rejectsInvalidParameters() {
        assertBadRequest("", "INVALID", 0, 20);
        assertBadRequest("", "", -1, 20);
        assertBadRequest("", "", 1001, 20);
        assertBadRequest("", "", 0, 0);
        assertBadRequest("", "", 0, 101);
        assertBadRequest("a".repeat(81), "", 0, 20);
    }

    @Test
    void officeSearchReturnsCorrectHttpResponse() throws Exception {

        mockMvc.perform(get("/api/products/search")
                        .param("q", " ALPHA ")
                        .param("category", "OFFICE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-007"))
                .andExpect(jsonPath("$.items[0].name").value("Alpha Notebook"))
                .andExpect(jsonPath("$.items[0].category").value("OFFICE"))
                .andExpect(jsonPath("$.items[0].priceCents").value(1599));
    }

    @Test
    void invalidHttpParametersReturn400() throws Exception {

        mockMvc.perform(get("/api/products/search")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search")
                        .param("size", "xyz"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search")
                        .param("page", "1001"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search")
                        .param("category", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void noMatchesReturnEmptyPageWithZeroTotals() throws Exception {

        mockMvc.perform(get("/api/products/search")
                        .param("q", "NonExistentProduct"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void productResponseDoesNotExposeInternalFields() throws Exception {

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").exists())
                .andExpect(jsonPath("$.items[0].name").exists())
                .andExpect(jsonPath("$.items[0].category").exists())
                .andExpect(jsonPath("$.items[0].priceCents").exists())
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                .andExpect(jsonPath("$.items[0].active").doesNotExist());
    }



    private void assertBadRequest(
            String q, String category, int page, int size
    ) {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.search(q, category, page, size)
        );

        assertEquals(400, exception.getStatusCode().value());
    }
}