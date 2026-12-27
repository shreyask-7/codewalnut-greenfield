package com.shreyas.catalog;

import com.shreyas.catalog.dto.ProductSearchResponse;
import com.shreyas.catalog.service.ProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.mongodb.uri=mongodb://localhost:27017/codewalnut_test"
})
class ProductSearchIntegrationTest {

    @Autowired
    private ProductService productService;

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