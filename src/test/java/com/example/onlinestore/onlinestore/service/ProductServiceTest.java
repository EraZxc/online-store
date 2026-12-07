package com.example.onlinestore.onlinestore.service;
import com.example.onlinestore.model.Product;
import com.example.onlinestore.repository.ProductRepository;

import com.example.onlinestore.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void shouldFindProductById(){
        Product product = new Product();
        product.setId(1L);
        product.setName("iPhone 16");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("iPhone 16", result.getName());

        verify(productRepository).findById(1L);
    }

}
