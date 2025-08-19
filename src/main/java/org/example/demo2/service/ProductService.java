package org.example.demo2.service;

import org.example.demo2.model.dto.CategoryDTO;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.model.dto.UserDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface ProductService {
    ProductDTO createProduct(ProductDTO productDTO, Integer categoryID);

    ProductDTO updateProduct(ProductDTO productDTO, Integer productID);

    void deleteProductById(Integer productID);
//
//    List<ProductDTO> getProductByCategory(Integer categoryID);
//
//    List<ProductDTO> getProductByUser(Integer userID);

    List<ProductDTO> getAll();

    List<ProductDTO> searchProduct(String keyword);

    ProductDTO findById(Integer productID);


}
