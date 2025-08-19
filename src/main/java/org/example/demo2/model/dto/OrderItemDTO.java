package org.example.demo2.model.dto;

import lombok.Data;
import org.example.demo2.model.entity.OrderItem;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderItemDTO {
    private Integer productId;
    private String productName;
    private String quantity;
    private BigDecimal unitPrice;

}
