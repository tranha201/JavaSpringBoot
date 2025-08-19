package org.example.demo2.service.impl;

import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.model.entity.Category;
import org.example.demo2.model.entity.Product;
import org.example.demo2.model.entity.User;
import org.example.demo2.repository.*;
import org.example.demo2.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductServiceImplTest {
    @Mock
    private CartProductRepository cartProductRepository;

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void createProduct_success() {
        Product product = new Product();
        product.setName("test");
        product.setDescription("description");

        Category category = new Category();
        category.setCategoryId(1);
        category.setName("test");
        category.setDescription("description");

        ProductDTO dto = new ProductDTO();
        dto.setName("Phone");
        dto.setDescription("Smartphone");
        dto.setPrice(dto.getPrice());
        dto.setIsActive(true);
        dto.setImageUrl("img.png");
        dto.setStockQuantity(dto.getStockQuantity());

        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(productRepository.save(product)).thenReturn(product);
        when(modelMapper.map(product, ProductDTO.class)).thenReturn(dto);
        when(modelMapper.map(dto, Product.class)).thenReturn(product);

        ProductDTO result = productService.createProduct(dto,1);
        assertNotNull(result);
        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getDescription(), result.getDescription());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getStockQuantity(), result.getStockQuantity());
        assertEquals(dto.getIsActive(), result.getIsActive());
        assertEquals(dto.getImageUrl(), result.getImageUrl());
        assertEquals(dto.getStockQuantity(), result.getStockQuantity());
        verify(productRepository, times(1)).save(any(Product.class));


    }

    @Test
    void createProduct_categoryNotFound_throwException() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("test");
        when(categoryRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(productDTO,1));

    }

    @Test
    void updateProduct_success() {
        Product product = new Product();
        product.setName("test");
        product.setDescription("description");

        Category category = new Category();
        category.setCategoryId(1);
        category.setName("test");
        category.setDescription("description");

        ProductDTO dto = new ProductDTO();
        dto.setName("test");
        dto.setDescription("description");
        dto.setCategoryId(1);
        dto.setIsActive(true);

        User user = new User();
        user.setId(1);
        user.setUserName("test");
        user.setEmail("test@test.com");

        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);
        when(productRepository.save(product)).thenReturn(product);

        ProductDTO result = productService.updateProduct(dto,1);
        assertNotNull(result);
        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getDescription(), result.getDescription());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getStockQuantity(), result.getStockQuantity());
        assertEquals(dto.getIsActive(), result.getIsActive());
        assertEquals(dto.getImageUrl(), result.getImageUrl());
        assertEquals(dto.getStockQuantity(), result.getStockQuantity());
        verify(categoryRepository, times(1)).findById(1);

    }

    @Test
    void updateProduct_throwsException() {

        when(categoryRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(null,1));
    }

    @Test
    void deleteProductById_success() {
        Product product = new Product();
        product.setName("test");
        product.setDescription("description");

        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        productService.deleteProductById(1);
        verify(productRepository, times(1)).delete(product);

    }

    @Test
    void deleteProductById_throwsException() {
        when(productRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProductById(1));

    }

    @Test
    void getAll_succes() {
        Product product1 = new Product();
        product1.setName("test");
        product1.setDescription("description");

        Product product2 = new Product();
        product2.setName("test");
        product2.setDescription("description");

        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));
        List<ProductDTO> result = productService.getAll();
        assertNotNull(result);
        assertEquals(2, result.size());

    }

    @Test
    void searchProduct() {
        Product product1 = new Product();
        product1.setName("test");
        product1.setDescription("description");

        when(productRepository.findAll()).thenReturn(List.of(product1));
        List<ProductDTO> result = productService.searchProduct("description");
        assertNotNull(result);
        assertEquals(1, result.size());

    }

    @Test
    void findById_success() {
        Product product1 = new Product();
        product1.setName("test");
        product1.setDescription("description");
        when(productRepository.findById(1)).thenReturn(Optional.of(product1));
        ProductDTO result = productService.findById(1);
        assertNotNull(result);
        assertEquals(product1.getName(), result.getName());
    }

    @Test
    void findById_notFound() {
        when(productRepository.findById(1)).thenReturn(Optional.empty());

        ProductDTO result = productService.findById(1);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isNull();
    }
}