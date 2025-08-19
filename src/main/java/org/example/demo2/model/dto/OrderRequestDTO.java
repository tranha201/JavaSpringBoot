package org.example.demo2.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDTO {
    private Integer userId;
    private String shippingAddress;
    private String status;

}
