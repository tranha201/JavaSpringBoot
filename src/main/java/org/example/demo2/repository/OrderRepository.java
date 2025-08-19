package org.example.demo2.repository;

import org.example.demo2.model.dto.OrderItemDTO;
import org.example.demo2.model.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findAllByUserId(Integer userId);
}


