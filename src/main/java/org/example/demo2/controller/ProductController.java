package org.example.demo2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Product", description = "Quản lý sản phẩm")
public class ProductController {

    @Autowired
    private ProductService productService;


    @Operation(summary = "Tạo sản phẩm mới")
    @PostMapping("/create/{categoryID}")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO, @PathVariable int categoryID) {
        return new ResponseEntity<>(productService.createProduct(productDTO, categoryID), HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách sản phẩm")
    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok().body(productService.getAll());
    }

    @Operation(summary = "Tìm sản phẩm theo ID")
    @GetMapping("/find-by-id/{productID}")
    public ProductDTO findById(@PathVariable int productID) {
        return productService.findById(productID);
    }

    @Operation(summary = "Tìm sản phẩm theo từ khóa")
    @GetMapping("/search-by/{keyword}")
    public List<ProductDTO> searchPosts(@PathVariable String keyword) {
        return productService.searchProduct(keyword);
    }

    @Operation(summary = "Cập nhật sản phẩm")
    @PutMapping("/update-by-id/{productID}")
    public ProductDTO updateById(@Valid @RequestBody ProductDTO productDTO, @PathVariable int productID) {
        return productService.updateProduct(productDTO, productID);
    }

    @Operation(summary = "Xóa sản phẩm")
    @DeleteMapping("/delete-by-id/{productID}")
    public ResponseEntity<?> deleteById(@PathVariable Integer productID) {
        productService.deleteProductById(productID);
        return new ResponseEntity<>(new String("Delete Post successful"), HttpStatus.OK);
    }


}
