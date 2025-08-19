package org.example.demo2.service.impl;

import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.model.entity.Category;
import org.example.demo2.model.entity.Product;
import org.example.demo2.model.entity.User;
import org.example.demo2.repository.CategoryRepository;
import org.example.demo2.repository.ProductRepository;
import org.example.demo2.repository.UserRepository;
import org.example.demo2.security.JwtFilter;
import org.example.demo2.security.JwtUtil;
import org.example.demo2.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public ProductDTO createProduct(ProductDTO productDTO, Integer categoryID) {
        Product product = modelMapper.map(productDTO, Product.class);
//        User user = userRepository.findByEmail(JwtFilter.CURRENT_USER);
        Category category = categoryRepository.findById(categoryID).orElse(null);
        if (category == null) {
            throw new ResourceNotFoundException("Category", "id", categoryID);
        }
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setCreateAt(LocalDate.now());
        product.setUpdateAt(LocalDate.now());
        product.setCreateBy(JwtFilter.CURRENT_USER);
        product.setUpdateBy(JwtFilter.CURRENT_USER);
        product.setActive(productDTO.getIsActive());
        product.setImageUrl(productDTO.getImageUrl());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setId(product.getId());
        product.setCategoryId(category.getCategoryId());
        productRepository.save(product);
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDTO, Integer productID) {
        Product product = productRepository.findById(productID).orElseThrow(
                () -> new ResourceNotFoundException("Product", "id", productID)
        );
        Category category = this.categoryRepository.findById(productDTO.getCategoryId()).orElse(null);
        if (category == null) {
            throw new ResourceNotFoundException("Category", "id", productDTO.getCategoryId());
        }
        User user = userRepository.findByEmail(JwtFilter.CURRENT_USER);
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setUpdateAt(LocalDate.now());
        product.setUpdateBy(user.getUsername());
        product.setActive(productDTO.getIsActive());
        product.setImageUrl(productDTO.getImageUrl());
        product.setStockQuantity(productDTO.getStockQuantity());
//        product.setCategory(category);
        productRepository.save(product);
        return productDTO;

    }

    @Override
    public void deleteProductById(Integer productID) {
        Product product = productRepository.findById(productID).orElseThrow(
                () -> new ResourceNotFoundException("Product", "id", productID)
        );
        productRepository.delete(product);

    }


    @Override
    public List<ProductDTO> getAll() {
        return productRepository.findAll().stream().map(p -> modelMapper.map(p, ProductDTO.class)).collect(Collectors.toList());
    }

    @Override
    public List<ProductDTO> searchProduct(String keyword) {
        List<Product> products = productRepository.searchByTitle("%" + keyword + "%");
        List<ProductDTO> productDTOS = products.stream().map(productDTO -> modelMapper.map(productDTO, ProductDTO.class)).collect(Collectors.toList());
        return productDTOS;
    }

    @Override
    public ProductDTO findById(Integer productID) {
        Product product = productRepository.findById(productID).orElse(null);
        if (product == null) {
            return new ProductDTO();
        }
        return modelMapper.map(product, ProductDTO.class);
    }
}



