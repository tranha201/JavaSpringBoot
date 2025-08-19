package org.example.demo2.service.impl;

import org.example.demo2.exception.ObjectAlreadyExistsException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.model.entity.Category;
import org.example.demo2.repository.CategoryRepository;
import org.example.demo2.service.CategoryService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category categoryEntity = categoryRepository.findByName(categoryDTO.getName());
        if (categoryEntity != null) {
            throw new ObjectAlreadyExistsException("Category","name",categoryDTO.getName());
        }else{
            categoryEntity = modelMapper.map(categoryDTO, Category.class);
            categoryEntity.setName(categoryDTO.getName());
            categoryEntity.setDescription(categoryDTO.getDescription());
            categoryEntity.setCreateAt(LocalDate.now());
            categoryEntity.setUpdateAt(LocalDate.now());
            categoryRepository.save(categoryEntity);
            return modelMapper.map(categoryEntity, CategoryDTO.class);
        }

    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Integer categoryID) {
        Category categoryEntity = categoryRepository.findById(categoryID).orElseThrow(
                ()->new ResourceNotFoundException("Category","id",categoryID)
        );
        categoryEntity.setName(categoryDTO.getName());
        categoryEntity.setDescription(categoryDTO.getDescription());
        categoryEntity.setUpdateAt(LocalDate.now());
        categoryRepository.save(categoryEntity);
        return modelMapper.map(categoryEntity, CategoryDTO.class);
    }

    @Override
    public boolean deleteCategory(Integer categoryID) {
        Category category = categoryRepository.findById(categoryID).orElseThrow(
                ()->new ResourceNotFoundException("Category","id",categoryID)
        );
        categoryRepository.delete(category);
        return true;
    }

    @Override
    public List<CategoryDTO> getAll() {
        return categoryRepository.findAll().stream().map(category -> modelMapper.map(category, CategoryDTO.class)).collect(Collectors.toList());
    }

    @Override
    public CategoryDTO findById(Integer categoryID) {
        Category category =  categoryRepository.findById(categoryID).orElse(null);
        if (category == null) {
            return new CategoryDTO();
        }

        return modelMapper.map(category, CategoryDTO.class);
    }
}
