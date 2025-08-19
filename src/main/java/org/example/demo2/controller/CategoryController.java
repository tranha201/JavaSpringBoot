package org.example.demo2.controller;

import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {
    @Autowired
    CategoryService categoryService;

    @GetMapping("/find-all")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok().body(categoryService.getAll());
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody CategoryDTO categoryDTO) {
        return ResponseEntity.ok().body(categoryService.createCategory(categoryDTO));
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@RequestBody CategoryDTO categoryDTO) {
        return ResponseEntity.ok().body(categoryService.updateCategory(categoryDTO, categoryDTO.getCategoryID()));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestBody CategoryDTO categoryDTO) {
        return ResponseEntity.ok().body(categoryService.deleteCategory(categoryDTO.getCategoryID()));
    }
}
