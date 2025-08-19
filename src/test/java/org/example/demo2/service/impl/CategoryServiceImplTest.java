package org.example.demo2.service.impl;

import org.example.demo2.exception.ObjectAlreadyExistsException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.model.entity.Category;
import org.example.demo2.repository.CartRepository;
import org.example.demo2.repository.CategoryRepository;
import org.example.demo2.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private CategoryServiceImpl categoryServiceImpl;

    @Test
    void createCategory_success() {
        // GIVEN
        CategoryDTO inputDTO = new CategoryDTO();
        inputDTO.setName("test1");
        inputDTO.setDescription("Test description");

        // Mock: findByName trả về null => chưa tồn tại
        when(categoryRepository.findByName("test1")).thenReturn(null);

        // Mock mapping từ DTO -> Entity
        Category mappedEntity = new Category();
        mappedEntity.setName("test1");
        mappedEntity.setDescription("Test description");
        when(modelMapper.map(inputDTO, Category.class)).thenReturn(mappedEntity);

        // Mock mapping từ Entity -> DTO sau khi save
        CategoryDTO mappedBackDTO = new CategoryDTO();
        mappedBackDTO.setName("test1");
        mappedBackDTO.setDescription("Test description");
        when(modelMapper.map(mappedEntity, CategoryDTO.class)).thenReturn(mappedBackDTO);

        // WHEN
        CategoryDTO result = categoryServiceImpl.createCategory(inputDTO);

        // THEN
        assertNotNull(result);
        assertEquals("test1", result.getName());
        assertEquals("Test description", result.getDescription());

        // Verify các hành vi
        verify(categoryRepository).findByName("test1");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_alreadyExists() {
        // GIVEN
        CategoryDTO inputDTO = new CategoryDTO();
        inputDTO.setName("test1");

        // Mock: findByName trả về Category => đã tồn tại
        Category existing = new Category();
        existing.setName("test1");
        when(categoryRepository.findByName("test1")).thenReturn(existing);

        // WHEN + THEN
        assertThrows(ObjectAlreadyExistsException.class,
                () -> categoryServiceImpl.createCategory(inputDTO));

        verify(categoryRepository).findByName("test1");
        verify(categoryRepository, never()).save(any(Category.class));
    }
    @Test
    void updateCategory_success() {

        CategoryDTO dto = new CategoryDTO();
        dto.setName("test1");
        dto.setDescription("Test description");

        Category existing = new Category();
        existing.setName("test1");
        existing.setDescription("Test description");


        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(existing));
        when(modelMapper.map(existing, CategoryDTO.class)).thenReturn(dto);

        CategoryDTO result = categoryServiceImpl.updateCategory(dto,anyInt());
        assertNotNull(result);
        assertEquals("test1", result.getName());
        verify(categoryRepository).save(any(Category.class));

    }

    @Test
    void updateCategory_notFound() {

        when(categoryRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,() -> categoryServiceImpl.updateCategory(new CategoryDTO(),anyInt()));
    }



    @Test
    void deleteCategory_success() {
        Category existing = new Category();
        existing.setCategoryId(1);

        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(existing));

        boolean result = categoryServiceImpl.deleteCategory(1);
        assertTrue(result);
        verify(categoryRepository).delete(existing);
    }

    @Test
    void deleteCategory_notFound() {
       when(categoryRepository.findById(anyInt())).thenReturn(Optional.empty());
       assertThrows(ResourceNotFoundException.class,() -> categoryServiceImpl.deleteCategory(1));
    }

    @Test
    void getAll_sucess() {
       Category cat1 = new Category();
       cat1.setCategoryId(1);
       Category cat2 = new Category();
       cat2.setCategoryId(2);

       when(categoryRepository.findAll()).thenReturn(Arrays.asList(cat1, cat2));
       when(modelMapper.map(any(Category.class), eq(CategoryDTO.class)))
               .thenAnswer(invocation -> {
                   Category c = invocation.getArgument(0);
                   CategoryDTO dto = new CategoryDTO();
                   dto.setName("test1");
                   return dto;
               });


       List<CategoryDTO> result = categoryServiceImpl.getAll();
       assertEquals(2, result.size());
       assertEquals("test1", result.get(0).getName());

    }

    @Test
    void findById() {
        Category category = new Category();
        category.setCategoryId(1);
        category.setName("test1");

        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryID(2);
        dto.setName("test1");

        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(category));
        when(modelMapper.map(category, CategoryDTO.class)).thenReturn(dto);
        CategoryDTO result = categoryServiceImpl.findById(2);
        assertNotNull(result);
        assertEquals("test1", result.getName());
        verify(categoryRepository).findById(anyInt());
    }
}