package org.example.demo2.service;

import org.example.demo2.model.dto.CartDTO;
import org.example.demo2.model.dto.CartSummaryResponseDTO;
import org.example.demo2.model.entity.Cart;

public interface CartService {
    CartSummaryResponseDTO addItem(Integer productId);
    CartSummaryResponseDTO getActiveCart();
    CartSummaryResponseDTO getCartSummary(Integer cartId);
    CartSummaryResponseDTO updateItem(Integer userId, Integer productId);
    CartSummaryResponseDTO removeItem(Integer userId, Integer productId);
    CartSummaryResponseDTO clearCart(Integer userId);



}
