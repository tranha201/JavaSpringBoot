package org.example.demo2.model.dto;

import lombok.Data;

@Data
public class CartProductDTO {

    private Integer id;

    private Integer cartId;

    private Integer productId;

    private ProductDTO product;

    private Integer quantity;
}
