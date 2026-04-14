package com.example.bestpractices.mapper;

import com.example.bestpractices.BaseTest;
import com.example.bestpractices.dto.ProductResponse;
import com.example.bestpractices.model.Product;
import com.example.bestpractices.napper.ProductToDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductToDtoTest extends BaseTest {

    private ProductToDto productToDto;

    @BeforeEach
    void setUp() {
        productToDto = new ProductToDto();
    }

    @Test
    void map_ShouldConvertProductListToProductResponseCorrectly() {
        // Given
        Product product1 = Product.builder()
                .id(1L)
                .name("Laptop")
                .category(Product.Category.ELECTRONICS)
                .inStock(true)
                .rating(4.8)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .name("Book")
                .category(Product.Category.BOOKS)
                .inStock(false)
                .rating(4.2)
                .build();

        List<Product> products = Arrays.asList(product1, product2);

        // When
        ProductResponse result = productToDto.map(products);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getCount());
        assertEquals(2, result.getData().size());

        ProductResponse.ProductDto dto1 = result.getData().get(0);
        assertEquals(1L, dto1.getId());
        assertEquals("Laptop", dto1.getName());
        assertEquals("ELECTRONICS", dto1.getCategory());
        assertTrue(dto1.isInStock());
        assertEquals(4.8, dto1.getRating());

        ProductResponse.ProductDto dto2 = result.getData().get(1);
        assertEquals(2L, dto2.getId());
        assertEquals("Book", dto2.getName());
        assertEquals("BOOKS", dto2.getCategory());
        assertFalse(dto2.isInStock());
        assertEquals(4.2, dto2.getRating());
    }
}
