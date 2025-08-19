package org.example.demo2.service;

import org.example.demo2.model.dto.OrderResponseDTO;

import java.nio.file.AccessDeniedException;
import java.util.List;

public interface OrderService {
 OrderResponseDTO createOrder(String shippingAddress);
List<OrderResponseDTO> getOrdersByUserId(Integer userId);
 void cancelOrder(Integer orderId) throws AccessDeniedException;
 void nextStepOrder(Integer orderId, boolean isStepFailed);
 void returnOrder(Integer orderId);



}
