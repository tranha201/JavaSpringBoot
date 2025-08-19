package org.example.demo2.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class CartSummaryResponseDTO {
    private int cartId;
    private int userId;
    private int totalPrice;
    private int totalQuantity;
//    private List<ProductDTO> listProduct;
    private List<CartProductDTO> listCartProduct;




}
