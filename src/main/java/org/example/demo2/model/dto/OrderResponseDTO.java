package org.example.demo2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class OrderResponseDTO {
    private Integer orderId;
    private Integer userId;
    private Integer cartId;
    private String shippingAddress;
    private BigDecimal totalAmount;
    private BigDecimal discount;
    private LocalDate creatAt;
    private LocalDate updateAt;
    private OrderStatus status;
    private List<OrderItemDTO> listOderItems;
}
