package org.example.demo2.service;

import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.model.dto.UserDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface CategoryService {
    CategoryDTO createCategory(CategoryDTO categoryDTO);

    CategoryDTO updateCategory(CategoryDTO categoryDTO, Integer categoryID);

    boolean deleteCategory(Integer categoryID);

    List<CategoryDTO> getAll();

    CategoryDTO findById(Integer categoryID);

}
