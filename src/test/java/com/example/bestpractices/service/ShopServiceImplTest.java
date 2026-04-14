package com.example.bestpractices.service;

import com.example.bestpractices.BaseTest;
import com.example.bestpractices.dto.ProductResponse;
import com.example.bestpractices.model.Product;
import com.example.bestpractices.napper.ProductToDto;
import com.example.bestpractices.repository.InMemoryShopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShopServiceImplTest extends BaseTest {
    InMemoryShopRepository repository;
    ProductToDto productToDto;
    ShopServiceImpl shopService;
    DiscountService discountService;
    OrderService orderService;
    UserService userService;

    ShopServiceImplTest(){
        this.repository = mock();
        this.discountService = mock();
        this.userService = mock();
        this.orderService = mock();
        this.productToDto = new ProductToDto();
        this.shopService = spy(new ShopServiceImpl(repository, discountService,
                orderService, userService, productToDto));
    }

    @Test
    void getProductsByCategory_shouldReturnTrue(){

        //given
        Product.Category category = Product.Category.FOOD;
        Product product = Product.builder()
                .id(123123L)
                .name("new product")
                .category(category)
                .build();
        ProductResponse given = productToDto.map(List.of(product));

        when(repository.findProductsByCategory(category)).thenReturn(
                List.of(product)
        );

        //when
        ProductResponse actualReturn =  shopService.getProductsByCategory(category.toString());

        //then
        assertEquals(actualReturn, given);
    }
}
