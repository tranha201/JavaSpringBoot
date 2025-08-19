package org.example.demo2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCartSummaryDTO {
    private OrderResponseDTO order;

    private CartSummaryResponseDTO cart;

}
