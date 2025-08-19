package org.example.demo2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.demo2.model.dto.AddToCartRequestDTO;
import org.example.demo2.model.dto.CartSummaryResponseDTO;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.service.CartService;
import org.example.demo2.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/carts")
@Tag(name = "Cart", description = "Quản lý gio hang")
public class CartController {

    @Autowired
    private CartService cartService;


    @Operation(summary = "Lấy danh sách giỏ hàng")
    @GetMapping("/active-cart")
    public ResponseEntity<?> getActiveCart() {
        return ResponseEntity.ok().body(cartService.getActiveCart());
    }


    @Operation(summary = "Lấy danh sách giỏ hàng")
    @GetMapping("/cart-summary/{cartId}")
    public ResponseEntity<?> getCartSummary(@PathVariable Integer cartId) {
        return ResponseEntity.ok().body(cartService.getCartSummary(cartId));
    }

    @Operation(summary = "Tạo giỏ hàng mới",
            description = "this is API to create cart for user by userId this is API to create cart for user by userId")
    @PostMapping("/user/{userId}/add")
    public ResponseEntity<CartSummaryResponseDTO> addItem(@Valid @RequestBody AddToCartRequestDTO requestDTO, @PathVariable String userId) {
        return new ResponseEntity<>(cartService.addItem(requestDTO.getProductId()), HttpStatus.CREATED);
    }

    @Operation(summary = "Cập nhật giỏ hàng")
    @PutMapping("/update/{userId}/{productId}")
    public ResponseEntity<CartSummaryResponseDTO> updateItem(@PathVariable Integer userId, @PathVariable Integer productId) {
        var response = cartService.updateItem(userId, productId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{userId}/{productId}")
    public ResponseEntity<CartSummaryResponseDTO> deleteItem(@PathVariable Integer userId, @PathVariable Integer productId) {
        cartService.removeItem(userId, productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<CartSummaryResponseDTO> clearCart(@PathVariable Integer userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }

}
